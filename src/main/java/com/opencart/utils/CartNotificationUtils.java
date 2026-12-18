
package com.opencart.utils;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class CartNotificationUtils {

    private static final By SUCCESS_ALERT =
            By.cssSelector(".alert-success");

    private CartNotificationUtils() {
    }

    public static String waitForCartSuccess(
            WebDriver driver,
            String productName) {

        WebDriverWait wait =
                new WebDriverWait(
                    driver,
                    Duration.ofSeconds(
                        ConfigReader.getIntProperty(
                            "explicitWait"
                        )
                    )
                );

        return wait.until(currentDriver -> {

            for (WebElement alert :
                    currentDriver.findElements(
                        SUCCESS_ALERT
                    )) {

                if (!alert.isDisplayed()) {

                    continue;
                }

                String message = alert.getText();

                String normalized =
                        message.toLowerCase(
                            Locale.ROOT
                        );

                if (normalized.contains(
                        productName.toLowerCase(
                            Locale.ROOT
                        ))
                    && normalized.contains(
                        "shopping cart"
                    )) {

                    return message;
                }
            }

            return null;
        });
    }
}
