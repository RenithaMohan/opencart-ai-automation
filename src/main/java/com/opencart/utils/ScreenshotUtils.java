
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

import com.epam.healenium.SelfHealingDriver;

public final class ScreenshotUtils {

    private ScreenshotUtils() {
        // Prevent object creation
    }

    // Get the original WebDriver from Healenium
    private static WebDriver getScreenshotDriver(WebDriver driver) {

        if (driver instanceof SelfHealingDriver) {
            return ((SelfHealingDriver) driver).getDelegate();
        }

        return driver;
    }

    // Capture screenshot and save it
    public static String captureScreenshot(
            WebDriver driver, String testName) {

        try {

            WebDriver actualDriver = getScreenshotDriver(driver);

            if (!(actualDriver instanceof TakesScreenshot)) {
                System.err.println(
                    "Driver does not support screenshot capture."
                );
                return null;
            }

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

            Path screenshotDirectory = Path.of("screenshots");

            Files.createDirectories(screenshotDirectory);

            Path destination =
                    screenshotDirectory.resolve(fileName);

            byte[] screenshot =
                    ((TakesScreenshot) actualDriver)
                    .getScreenshotAs(OutputType.BYTES);

            Files.write(destination, screenshot);

            return destination.toAbsolutePath().toString();

        } catch (Exception e) {

            System.err.println(
                "Unable to capture screenshot: " + e.getMessage()
            );

            return null;
        }
    }

    // Capture screenshot as Base64
    public static String captureBase64(WebDriver driver) {

        try {

            WebDriver actualDriver = getScreenshotDriver(driver);

            if (!(actualDriver instanceof TakesScreenshot)) {
                throw new IllegalStateException(
                    "Driver does not support screenshot capture."
                );
            }

            return ((TakesScreenshot) actualDriver)
                    .getScreenshotAs(OutputType.BASE64);

        } catch (Exception e) {

            throw new IllegalStateException(
                "Unable to capture Base64 screenshot", e
            );
        }
    }
}
