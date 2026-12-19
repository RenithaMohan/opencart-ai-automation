package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.opencart.utils.JavaScriptUtils;
import com.opencart.utils.WaitUtils;

public class MyAccountPage extends BasePage {

    private final By editAccountLink =
        By.linkText("Edit your account information");

    private final By changePasswordLink =
        By.linkText("Change your password");

    private final By logoutLink =
        By.linkText("Logout");

    private final By successMessage =
        By.cssSelector(".alert-success");

    public MyAccountPage(WebDriver driver) {
        super(driver);
    }
    
    private final By wishlistLink =
    	    By.cssSelector(
    	        "#content a[href*='account/wishlist']"
    	    );
    
    private final By orderHistoryLink =
            By.linkText("View your order history");

    public void waitForAccountPage() {

        WaitUtils.waitForUrlContains(
            driver, "account/account"
        );

        WaitUtils.waitForVisibility(
            driver, editAccountLink
        );
    }

    public boolean isAccountPageDisplayed() {

        return driver.getCurrentUrl()
                .contains("account/account")
            && isElementDisplayed(editAccountLink)
            && isElementDisplayed(changePasswordLink);
    }

    public EditAccountPage navigateToEditAccount() {

        waitForAccountPage();

        System.out.println(
            "Navigating to Edit Account page"
        );

        System.out.println(
            "URL before clicking: "
                + driver.getCurrentUrl()
        );

        System.out.println(
            "Edit Account href: "
                + driver.findElement(editAccountLink)
                        .getAttribute("href")
        );

        clickElement(editAccountLink);

        EditAccountPage editAccountPage =
            new EditAccountPage(driver);

        System.out.println(
            "URL after clicking: "
                + driver.getCurrentUrl()
        );

        editAccountPage.waitForEditAccountPage();

        return editAccountPage;
    }

    public String getSuccessMessage() {

        WaitUtils.waitForVisibility(
            driver, successMessage
        );

        return getElementText(successMessage);
    }

    public LogoutPage logout() {

        waitForAccountPage();

        System.out.println("Logging out customer");

        JavaScriptUtils.scrollAndClick(
            driver, logoutLink
        );

        LogoutPage logoutPage =
            new LogoutPage(driver);

        logoutPage.waitForLogoutPage();

        return logoutPage;
    }
    

public WishlistPage navigateToWishlistPage() {

    clickElement(wishlistLink);

    return new WishlistPage(driver);
}

public OrderHistoryPage navigateToOrderHistory() {

    clickElement(orderHistoryLink);

    OrderHistoryPage historyPage =
            new OrderHistoryPage(driver);

    historyPage.waitForOrderHistory();

    return historyPage;
}

}