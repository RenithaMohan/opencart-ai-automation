
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.WaitUtils;

public class LogoutPage extends BasePage {

    private final By logoutHeading =
        By.cssSelector("#content h1");
    

    public LogoutPage(WebDriver driver) {

        super(driver);
    }

    public void waitForLogoutPage() {
        WaitUtils.waitForUrlContains(driver, "account/logout");
        WaitUtils.waitForVisibility(driver, logoutHeading);
    }


    public String getLogoutHeading() {

        return getElementText(logoutHeading);
    }

    public boolean isLogoutPageDisplayed() {

        return driver.getCurrentUrl()
                .contains("account/logout")

            && isElementDisplayed(logoutHeading);
    }
}
