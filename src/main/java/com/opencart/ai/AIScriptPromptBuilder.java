
package com.opencart.ai;

public class AIScriptPromptBuilder {

    public static String buildPrompt(
            String testCaseId,
            String testCaseTitle,
            String testSteps,
            String expectedResult,
            String locators) {

        return """
                Act as a Senior Selenium Automation Engineer.

                Generate Java Selenium WebDriver automation code.

                Test Case ID: %s
                Test Case Title: %s

                Test Steps:
                %s

                Expected Result:
                %s

                Available Locators:
                %s

                Technical Requirements:
                1. Use Java 17.
                2. Use Selenium WebDriver.
                3. Use TestNG.
                4. Use By locators.
                5. Use explicit WebDriverWait.
                6. Use Assert for validation.
                7. Do not use Thread.sleep().
                8. Do not use Cucumber.
                9. Do not create a main method.
                10. Do not create a WebDriver instance.
                11. Assume WebDriver is already available as driver.
                12. Generate one TestNG test method only.
                13. Use the provided locators.
                14. Do not invent additional locators.
                15. Do not include explanations or Markdown code fences.

                Return only Java code.
                """.formatted(
                    testCaseId,
                    testCaseTitle,
                    testSteps,
                    expectedResult,
                    locators
                );
    }
}
