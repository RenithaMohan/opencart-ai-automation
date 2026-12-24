
package com.opencart.ai.testdata;

public class AITestDataPromptBuilder {

    public static String buildPrompt() {

        return """
                Act as a Senior QA Automation Engineer.

                Application: OpenCart E-commerce
                Module: Customer Registration

                Generate exactly 8 test data records.

                Application requirements:
                1. First name is mandatory.
                2. Last name is mandatory.
                3. Email is mandatory and must have a valid format.
                4. Password is mandatory.
                5. Confirm password must match password.
                6. Use fictional test data only.

                Generate these categories:
                1. POSITIVE - 2 records
                2. NEGATIVE - 2 records
                3. BOUNDARY - 2 records
                4. EMPTY - 2 records

                Return only a valid JSON array.

                Each object must contain these fields:

                {
                  "testDataId": "TD001",
                  "category": "POSITIVE",
                  "firstName": "Arun",
                  "lastName": "Kumar",
                  "email": "arun@example.com",
                  "password": "Test@12345",
                  "confirmPassword": "Test@12345",
                  "description": "Valid registration data"
                }

                Rules:
                1. Use unique testDataId values.
                2. Use unique non-empty email addresses.
                3. Use example.com for fictional email addresses.
                4. Negative data must contain an intentional invalid input.
                5. Boundary data must demonstrate boundary conditions.
                6. Empty data must contain at least one empty field.
                7. Do not add explanations outside the JSON array.
                8. Do not use Markdown code fences.
                9. Do not include real personal information.
                """;
    }
}
