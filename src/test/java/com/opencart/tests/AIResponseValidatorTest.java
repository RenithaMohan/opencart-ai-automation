
package com.opencart.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.validation.AIResponseValidator;

public class AIResponseValidatorTest {

    private final AIResponseValidator validator =
            new AIResponseValidator();

    @Test
    public void verifyNullResponseIsRejected() {

        List<String> errors =
                validator.validateTextResponse(null);

        Assert.assertFalse(errors.isEmpty());
    }

    @Test
    public void verifyEmptyResponseIsRejected() {

        List<String> errors =
                validator.validateTextResponse("");

        Assert.assertFalse(errors.isEmpty());
    }

    @Test
    public void verifyShortResponseIsRejected() {

        List<String> errors =
                validator.validateTextResponse("OK");

        Assert.assertFalse(errors.isEmpty());
    }

    @Test
    public void verifyValidTextResponseIsAccepted() {

        List<String> errors =
                validator.validateTextResponse(
                        "Smoke testing verifies critical application functions."
                );

        Assert.assertTrue(errors.isEmpty());
    }

    @Test
    public void verifyInvalidJsonIsRejected() {

        List<String> errors =
                validator.validateActualJson(
                        "{ invalid json response }"
                );

        Assert.assertFalse(errors.isEmpty());
    }

    @Test
    public void verifyValidJsonIsAccepted() {

        List<String> errors =
                validator.validateActualJson(
                        """
                        {
                          "title": "Verify login",
                          "expectedResult": "Login successful"
                        }
                        """
                );

        Assert.assertTrue(errors.isEmpty());
    }

    @Test
    public void verifyJsonArrayIsRejectedByObjectValidator() {

        List<String> errors =
                validator.validateActualJson(
                        """
                        [
                          {"id": "TC001"},
                          {"id": "TC002"}
                        ]
                        """
                );

        Assert.assertFalse(errors.isEmpty());
    }
}
