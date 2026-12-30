
package com.opencart.ai.validation;

import java.util.ArrayList;
import java.util.List;

public class AIResponseValidator {

    public List<String> validateTextResponse(String response) {

        List<String> errors = new ArrayList<>();

        if (response == null) {
            errors.add("AI response is null");
            return errors;
        }

        if (response.isBlank()) {
            errors.add("AI response is empty");
            return errors;
        }

        if (response.trim().length() < 10) {
            errors.add("AI response is too short");
        }

        return errors;
    }

    public List<String> validateJsonResponse(String response) {

        List<String> errors = new ArrayList<>();

        if (response == null || response.isBlank()) {
            errors.add("JSON response is empty");
            return errors;
        }

        String cleaned = response.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll(
                    "(?s)^```(?:json)?\\s*", "");

            cleaned = cleaned.replaceAll(
                    "\\s*```$", "");
        }

        if (!cleaned.startsWith("{")
                || !cleaned.endsWith("}")) {

            errors.add("Response does not appear to be a JSON object");
        }

        return errors;
    }

    public List<String> validateRequiredFields(
            List<String> requiredFields,
            List<String> actualFields) {

        List<String> errors = new ArrayList<>();

        if (requiredFields == null || actualFields == null) {
            errors.add("Field lists cannot be null");
            return errors;
        }

        for (String field : requiredFields) {

            if (field == null || field.isBlank()) {
                errors.add("Required field name is empty");
                continue;
            }

            if (!actualFields.contains(field)) {
                errors.add("Missing field: " + field);
            }
        }

        return errors;
    }
    
    

public List<String> validateActualJson(String response) {

    List<String> errors = new ArrayList<>();

    if (response == null || response.isBlank()) {
        errors.add("JSON response is empty");
        return errors;
    }

    try {

        com.fasterxml.jackson.databind.JsonNode node =
                new com.fasterxml.jackson.databind.ObjectMapper()
                        .readTree(response);

        if (node == null || !node.isObject()) {
            errors.add("Expected a JSON object");
        }

    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {

        errors.add("Invalid JSON: " + e.getOriginalMessage());
    }

    return errors;
}

}
