
package com.opencart.ai;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.opencart.ai.model.AITestCase;

public class AITestCaseParser {

    private static final ObjectMapper mapper =
            new ObjectMapper();

    private AITestCaseParser() {
        // Utility class
    }

    public static List<AITestCase> parseTestCases(
            String jsonResponse) throws Exception {

        if (jsonResponse == null || jsonResponse.isBlank()) {
            throw new IllegalArgumentException(
                    "AI JSON response cannot be empty");
        }

        String cleanedJson = cleanJsonResponse(jsonResponse);

        List<AITestCase> testCases = mapper.readValue(
                cleanedJson,
                new TypeReference<List<AITestCase>>() {}
        );

        if (testCases == null || testCases.isEmpty()) {
            throw new IllegalArgumentException(
                    "No test cases were generated");
        }

        return testCases;
    }

    private static String cleanJsonResponse(String response) {

        String cleaned = response.trim();

        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }

        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(
                    0, cleaned.length() - 3);
        }

        return cleaned.trim();
    }
}
