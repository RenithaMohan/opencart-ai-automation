
package com.opencart.tests;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.openqa.selenium.By;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.utils.WaitUtils;
import com.opencart.utils.ScreenshotUtils;
import com.opencart.utils.DropdownUtils;
import com.opencart.utils.JavaScriptUtils;
import com.opencart.utils.ActionsUtils;
import com.opencart.utils.WindowUtils;
import com.opencart.utils.AlertUtils;

@Test(groups = {
	    "regression",
	    "framework"
	})
public class UtilityValidationTest extends BaseTest {

    // Open local HTML test fixture

    private void openUtilityFixture() {

        URL fixture = getClass()
                .getClassLoader()
                .getResource("fixtures/utility-test.html");

        Assert.assertNotNull(
            fixture,
            "Utility test fixture not found"
        );

        getDriver().get(fixture.toExternalForm());
    }

    // UTIL-001: Validate explicit wait

    @Test
    public void verifyWaitUtility() {

        openUtilityFixture();

        getDriver().findElement(
            By.id("delayed-button")
        ).click();

        boolean result = WaitUtils.waitForText(
            getDriver(),
            By.id("delayed-message"),
            "Loaded successfully"
        );

        Assert.assertTrue(
            result,
            "Delayed message was not displayed"
        );
    }

    // UTIL-002: Validate screenshot capture

    @Test
    public void verifyScreenshotUtility()
            throws Exception {

        String screenshotPath =
                ScreenshotUtils.captureScreenshot(
                    getDriver(),
                    "OpenCartHomePage"
                );

        Path file = Path.of(screenshotPath);

        Assert.assertTrue(
            Files.isRegularFile(file),
            "Screenshot file was not created"
        );

        Assert.assertTrue(
            Files.size(file) > 0,
            "Screenshot file is empty"
        );

        System.out.println(
            "Screenshot saved: " + screenshotPath
        );
    }

    // UTIL-003: Validate dropdown selection

    @Test
    public void verifyDropdownUtility() {

        openUtilityFixture();

        DropdownUtils.selectByVisibleText(
            getDriver(),
            By.id("country"),
            "India"
        );

        String selected =
                DropdownUtils.getSelectedOption(
                    getDriver(),
                    By.id("country")
                );

        Assert.assertEquals(
            selected,
            "India"
        );
    }

    // UTIL-004: Validate JavaScriptExecutor

    @Test
    public void verifyJavaScriptUtility() {

        openUtilityFixture();

        String actualTitle =
                JavaScriptUtils.getDocumentTitle(
                    getDriver()
                );

        Assert.assertEquals(
            actualTitle,
            "Selenium Utility Test"
        );

        JavaScriptUtils.scrollToElement(
            getDriver(),
            By.id("bottom-heading")
        );
    }

    // UTIL-005: Validate mouse hover

    @Test
    public void verifyActionsUtility() {

        openUtilityFixture();

        ActionsUtils.hover(
            getDriver(),
            By.id("hover-target")
        );

        String message =
                WaitUtils.waitForVisibility(
                    getDriver(),
                    By.id("hover-message")
                ).getText();

        Assert.assertEquals(
            message,
            "Hover Successful"
        );
    }

    // UTIL-006: Validate window switching

    @Test
    public void verifyWindowUtility() {

        openUtilityFixture();

        String parentHandle =
                WindowUtils.getCurrentWindow(
                    getDriver()
                );

        Set<String> previousHandles =
                WindowUtils.getAllWindows(
                    getDriver()
                );

        getDriver().findElement(
            By.id("new-tab-link")
        ).click();

        String childHandle =
                WindowUtils.switchToNewWindow(
                    getDriver(),
                    previousHandles
                );

        try {

            Assert.assertNotEquals(
                childHandle,
                parentHandle
            );

            Assert.assertEquals(
                getDriver().getWindowHandles().size(),
                previousHandles.size() + 1
            );

        } finally {

            WindowUtils.closeAndSwitchBack(
                getDriver(),
                parentHandle
            );
        }

        Assert.assertEquals(
            getDriver().getWindowHandle(),
            parentHandle
        );
    }

    // UTIL-007: Validate simple alert

    @Test
    public void verifyAlertAccept() {

        openUtilityFixture();

        getDriver().findElement(
            By.id("show-alert")
        ).click();

        String actualMessage =
                AlertUtils.getAlertText(
                    getDriver()
                );

        AlertUtils.acceptAlert(getDriver());

        Assert.assertEquals(
            actualMessage,
            "Utility alert test"
        );
    }

    // UTIL-008: Validate confirmation dismissal

    @Test
    public void verifyAlertDismiss() {

        openUtilityFixture();

        getDriver().findElement(
            By.id("show-confirm")
        ).click();

        AlertUtils.dismissAlert(getDriver());

        String result =
                WaitUtils.waitForVisibility(
                    getDriver(),
                    By.id("result")
                ).getText();

        Assert.assertEquals(
            result,
            "Dismissed"
        );
    }

    // UTIL-009: Validate prompt text

    @Test
    public void verifyAlertPrompt() {

        openUtilityFixture();

        getDriver().findElement(
            By.id("show-prompt")
        ).click();

        AlertUtils.enterTextAndAccept(
            getDriver(),
            "Demo Customer"
        );

        String result =
                WaitUtils.waitForVisibility(
                    getDriver(),
                    By.id("result")
                ).getText();

        Assert.assertEquals(
            result,
            "Demo Customer"
        );
    }
}
