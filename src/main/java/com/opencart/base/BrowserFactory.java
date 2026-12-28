
package com.opencart.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;

import com.epam.healenium.SelfHealingDriver;

public final class BrowserFactory {

    private BrowserFactory() {
    }

    public static WebDriver createDriver(String browser) {

        if (browser == null || browser.isBlank()) {
            throw new IllegalArgumentException(
                    "Browser name cannot be empty");
        }

        WebDriver delegate;

        switch (browser.trim().toLowerCase()) {

            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                delegate = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                delegate = new FirefoxDriver();
                break;

            case "edge":
                delegate = new EdgeDriver();
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported browser: " + browser);
        }

        // Wrap Selenium WebDriver with Healenium
        return SelfHealingDriver.create(delegate);
    }
}
