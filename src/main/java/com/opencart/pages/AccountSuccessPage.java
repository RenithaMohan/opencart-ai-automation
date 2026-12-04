
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.WaitUtils;

public class AccountSuccessPage extends BasePage {

    private final By successHeading =
        By.cssSelector("#content h1");

    public AccountSuccessPage(WebDriver driver) {

        super(driver);
    }

    public void waitForSuccessPage() {

    	 WaitUtils.getWait(driver).until(
    		        ExpectedConditions.urlContains(
    		            "account/success"
    		        )
    		    );
        waitForElementVisible(successHeading);
    }

    public String getSuccessHeading() {

        return getElementText(successHeading);
    }

    public boolean isSuccessPageDisplayed() {

        return driver.getCurrentUrl()
                .contains("account/success")
            && isElementDisplayed(successHeading);
    }
}
