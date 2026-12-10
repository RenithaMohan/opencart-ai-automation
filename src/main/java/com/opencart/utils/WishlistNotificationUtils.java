
package com.opencart.utils;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WishlistNotificationUtils {

    private static final By NOTIFICATIONS =
        By.cssSelector(".alert-success, .alert-danger");

    private WishlistNotificationUtils() {
    }

    public static String waitForWishlistNotification(
            WebDriver driver) {

        WebDriverWait wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(
                ConfigReader.getIntProperty("explicitWait")
            )
        );

        return wait.until(currentDriver -> {

            List<WebElement> notifications =
                currentDriver.findElements(NOTIFICATIONS);

            for (WebElement notification : notifications) {

                if (!notification.isDisplayed()) {
                    continue;
                }

                String message =
                    notification.getText().trim();

                String normalizedMessage =
                    message.toLowerCase(Locale.ROOT);

                if (normalizedMessage.contains("wish list")
                        || normalizedMessage.contains("wishlist")) {

                    return message;
                }
            }

            return null;
        });
    }
}
