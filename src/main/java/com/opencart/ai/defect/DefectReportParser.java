
package com.opencart.ai.defect;

import com.fasterxml.jackson.databind.ObjectMapper;

public class DefectReportParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public DefectReport parse(String aiResponse)
            throws Exception {

        if (aiResponse == null || aiResponse.isBlank()) {
            throw new IllegalArgumentException(
                    "AI response is empty");
        }

        String cleaned = aiResponse.trim();

        // Remove Markdown code fences if present.
        cleaned = cleaned.replaceAll(
                "(?s)^```(?:json)?\\s*", "");

        cleaned = cleaned.replaceAll(
                "\\s*```$", "");

        // Extract the JSON object if extra text exists.
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');

        if (start == -1 || end <= start) {
            throw new IllegalArgumentException(
                    "No valid JSON object found in AI response");
        }

        String json = cleaned.substring(start, end + 1);

        return mapper.readValue(json, DefectReport.class);
    }
}
