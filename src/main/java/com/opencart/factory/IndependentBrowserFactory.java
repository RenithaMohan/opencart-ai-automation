
package com.opencart.factory;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import com.opencart.utils.ConfigReader;

public final class IndependentBrowserFactory {

    private IndependentBrowserFactory() {
    }

    public static WebDriver createBrowser(
            String browser) {

        WebDriver driver = switch (
                browser.trim()
                    .toLowerCase(Locale.ROOT)) {

            case "chrome" ->
                new ChromeDriver();

            case "firefox" ->
                new FirefoxDriver();

            case "edge" ->
                new EdgeDriver();

            default ->
                throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
                );
        };

        try {

            driver.manage()
                .window()
                .maximize();

            driver.manage()
                .timeouts()
                .pageLoadTimeout(
                    Duration.ofSeconds(
                        ConfigReader.getIntProperty(
                            "pageLoadTimeout"
                        )
                    )
                );

            return driver;

        } catch (RuntimeException exception) {

            try {
                driver.quit();
            } catch (RuntimeException cleanupError) {
                exception.addSuppressed(cleanupError);
            }

            throw exception;
        }
    }
}
