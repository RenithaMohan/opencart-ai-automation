
package com.opencart.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OllamaService {

    private static final Logger logger =
            LogManager.getLogger(OllamaService.class);

    private static final String API_URL =
            "http://localhost:11434/api/generate";

    private static final String MODEL = "qwen3:1.7b";

    private final HttpClient client;
    private final ObjectMapper mapper;

    public OllamaService() {

        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();

        mapper = new ObjectMapper();
    }

    public String generateResponse(String prompt)
            throws IOException, InterruptedException {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Prompt cannot be empty");
        }

        logger.info("Sending prompt to local AI model");

        Map<String, Object> requestData = Map.of(
                "model", MODEL,
                "prompt", prompt,
                "stream", false
        );

        String requestBody =
                mapper.writeValueAsString(requestData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofMinutes(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            throw new IOException(
                    "Ollama API failed. HTTP Status: "
                    + response.statusCode());
        }

        JsonNode jsonResponse =
                mapper.readTree(response.body());

        String aiResponse =
                jsonResponse.path("response").asText();

        if (aiResponse.isBlank()) {
            throw new IOException("AI response is empty");
        }

        logger.info("Local AI response received successfully");

        return aiResponse;
    }
}
