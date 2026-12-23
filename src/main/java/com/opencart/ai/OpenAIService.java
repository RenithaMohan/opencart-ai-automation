package com.opencart.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class OpenAIService {

    private static final Logger logger =
            LogManager.getLogger(OpenAIService.class);

    private static final String API_URL =
            "https://api.openai.com/v1/responses";

    private static final ObjectMapper mapper =
            new ObjectMapper();

    private static final HttpClient client =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(20))
                    .build();

    private final String apiKey;
    private final String model;

    public OpenAIService() {

        this.apiKey = System.getenv("OPENAI_API_KEY");

        this.model = System.getenv("OPENAI_MODEL");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OPENAI_API_KEY environment variable is missing");
        }

        if (model == null || model.isBlank()) {
            throw new IllegalStateException(
                    "OPENAI_MODEL environment variable is missing");
        }
    }

    public String generateText(String prompt)
            throws IOException, InterruptedException {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Prompt cannot be empty");
        }

        logger.info("Sending request to OpenAI API");

        Map<String, String> requestData = Map.of(
                "model", model,
                "input", prompt
        );

        String requestBody =
                mapper.writeValueAsString(requestData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        int statusCode = response.statusCode();

        logger.info("OpenAI API HTTP status: {}", statusCode);

        if (statusCode < 200 || statusCode >= 300) {

            String requestId = response.headers()
                    .firstValue("x-request-id")
                    .orElse("Unavailable");

            logger.error(
                    "OpenAI API request failed. Status: {}, Request ID: {}",
                    statusCode, requestId);

            throw new IOException(
                    "OpenAI API returned HTTP " + statusCode
                    + ". Request ID: " + requestId
            );
        }

        JsonNode root = mapper.readTree(response.body());

        StringBuilder output = new StringBuilder();

        JsonNode outputItems = root.path("output");

        for (JsonNode item : outputItems) {

            if ("message".equals(item.path("type").asText())) {

                JsonNode contentItems = item.path("content");

                for (JsonNode content : contentItems) {

                    if ("output_text".equals(
                            content.path("type").asText())) {

                        if (!output.isEmpty()) {
                            output.append("\n");
                        }

                        output.append(
                                content.path("text").asText());
                    }
                }
            }
        }

        if (output.isEmpty()) {
            throw new IOException(
                    "No text output was found in the API response");
        }

        logger.info("OpenAI API response received successfully");

        return output.toString();
    }
}