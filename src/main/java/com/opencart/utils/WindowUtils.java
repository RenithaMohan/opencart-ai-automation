
package com.opencart.utils;

import java.util.Set;
import java.util.HashSet;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;

public final class WindowUtils {

    private WindowUtils() {
        // Prevent object creation
    }

    // Retrieve current window

    public static String getCurrentWindow(
            WebDriver driver) {

        return driver.getWindowHandle();
    }

    // Retrieve all windows

    public static Set<String> getAllWindows(
            WebDriver driver) {

        return new HashSet<>(
            driver.getWindowHandles()
        );
    }

    // Switch to newly opened window

    public static String switchToNewWindow(
            WebDriver driver,
            Set<String> previousHandles) {

        String newHandle = WaitUtils.getWait(driver)
                .until(currentDriver -> {

                    Set<String> newHandles =
                            new HashSet<>(
                                currentDriver.getWindowHandles()
                            );

                    newHandles.removeAll(previousHandles);

                    if (newHandles.size() == 1) {

                        return newHandles.iterator().next();
                    }

                    if (newHandles.size() > 1) {

                        throw new IllegalStateException(
                            "Multiple new windows detected"
                        );
                    }

                    return null;
                });

        driver.switchTo().window(newHandle);

        return newHandle;
    }

    // Switch to specific window

    public static void switchToWindow(
            WebDriver driver, String windowHandle) {

        driver.switchTo().window(windowHandle);
    }

    // Open new browser tab

    public static String openNewTab(WebDriver driver) {

        driver.switchTo().newWindow(WindowType.TAB);

        return driver.getWindowHandle();
    }

    // Open new browser window

    public static String openNewWindow(WebDriver driver) {

        driver.switchTo().newWindow(WindowType.WINDOW);

        return driver.getWindowHandle();
    }

    // Close current window and return to parent

    public static void closeAndSwitchBack(
            WebDriver driver, String parentHandle) {

        String currentHandle =
                driver.getWindowHandle();

        if (currentHandle.equals(parentHandle)) {

            throw new IllegalStateException(
                "Cannot close the parent window"
            );
        }

        if (!driver.getWindowHandles()
                .contains(parentHandle)) {

            throw new IllegalStateException(
                "Parent window is not available"
            );
        }

        driver.close();

        driver.switchTo().window(parentHandle);
    }
}
