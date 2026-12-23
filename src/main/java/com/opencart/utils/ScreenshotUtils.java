
package com.opencart.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtils {

    private ScreenshotUtils() {
        // Prevent object creation
    }

    public static String captureScreenshot(
            WebDriver driver, String testName) {

        String timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
        );

        String safeName = testName.replaceAll(
            "[^a-zA-Z0-9_-]", "_"
        );

        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        String fileName = safeName
                + "_" + timestamp
                + "_" + uniqueId
                + ".png";

        Path screenshotDirectory =
                Path.of("screenshots");

        Path destination =
                screenshotDirectory.resolve(fileName);

        try {

            Files.createDirectories(screenshotDirectory);

            byte[] screenshot =
                    ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);

            Files.write(destination, screenshot);

            return destination.toAbsolutePath().toString();
            
            

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to save screenshot", e
            );
            
        }
        
        
    }

    // Capture screenshot as Base64

    public static String captureBase64(WebDriver driver) {

        return ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BASE64);
    }
}
