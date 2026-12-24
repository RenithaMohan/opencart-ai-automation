
package com.opencart.ai.testdata;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AITestDataParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<AITestData> parse(String response)
            throws Exception {

        if (response == null || response.isBlank()) {
            throw new IllegalArgumentException(
                    "AI response is empty");
        }

        String json = response.trim();

        // Remove Markdown opening fence if present
        if (json.startsWith("```json")) {
            json = json.substring(7);
        } else if (json.startsWith("```")) {
            json = json.substring(3);
        }

        // Remove Markdown closing fence
        if (json.endsWith("```")) {
            json = json.substring(0, json.length() - 3);
        }

        json = json.trim();

        // Extract the JSON array if extra text is present
        int start = json.indexOf('[');
        int end = json.lastIndexOf(']');

        if (start < 0 || end < start) {
            throw new IllegalArgumentException(
                    "Valid JSON array not found in AI response");
        }

        json = json.substring(start, end + 1);

        List<AITestData> dataList = mapper.readValue(
                json,
                new TypeReference<List<AITestData>>() {}
        );

        if (dataList == null) {
            return new ArrayList<>();
        }

        return dataList;
    }
}
