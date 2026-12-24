
package com.opencart.ai;

public class AIScriptValidator {

    public static String extractJavaCode(String response) {

        if (response == null || response.isBlank()) {
            throw new IllegalArgumentException(
                    "AI response is empty");
        }

        String code = response.trim();

        // Remove opening Markdown code fence
        if (code.startsWith("```java")) {
            code = code.substring(7);
        } else if (code.startsWith("```")) {
            code = code.substring(3);
        }

        // Remove closing Markdown code fence
        if (code.endsWith("```")) {
            code = code.substring(0, code.length() - 3);
        }

        return code.trim();
    }

    public static void validate(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Generated Java code is empty");
        }

        if (!code.contains("@Test")) {
            throw new IllegalArgumentException(
                    "TestNG @Test annotation is missing");
        }

        if (!code.contains("Assert.")) {
            throw new IllegalArgumentException(
                    "TestNG assertion is missing");
        }

        if (!code.contains("driver.")) {
            throw new IllegalArgumentException(
                    "WebDriver interaction is missing");
        }

        if (code.contains("Thread.sleep")) {
            throw new IllegalArgumentException(
                    "Thread.sleep is not allowed");
        }

        if (code.contains("Runtime.getRuntime")
                || code.contains("ProcessBuilder")) {
            throw new IllegalArgumentException(
                    "Potentially unsafe process execution detected");
        }
    }
}
