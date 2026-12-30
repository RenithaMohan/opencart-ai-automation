
package com.opencart.ai.validation;

public record AIValidationResult(
        String testName,
        boolean passed,
        String message,
        long responseTimeMillis
) {
}
