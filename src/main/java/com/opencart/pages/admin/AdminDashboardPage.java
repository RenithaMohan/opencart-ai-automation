
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminDashboardPage extends BasePage {

    private final By dashboardHeading =
            By.cssSelector(".page-header h1");

    private final By navigationMenu =
            By.id("menu");

    private final By logoutLink =
            By.cssSelector(
                "#header a[href*='common/logout']"
            );

    private final By dashboardTiles =
            By.cssSelector("#content .tile");

    public AdminDashboardPage(WebDriver driver) {

        super(driver);
    }

    public void waitForDashboard() {

        WaitUtils.waitForUrlContains(
            driver, "common/dashboard"
        );

        WaitUtils.waitForVisibility(
            driver, dashboardHeading
        );

        WaitUtils.waitForVisibility(
            driver, navigationMenu
        );
    }
    public boolean isDashboardDisplayed() {

        return getCurrentUrl()
                .contains("common/dashboard")
            && isElementDisplayed(dashboardHeading)
            && isElementDisplayed(navigationMenu);
    }

    public String getDashboardHeading() {

        return getElementText(dashboardHeading);
    }

    public int getDashboardTileCount() {

        return (int) driver
            .findElements(dashboardTiles)
            .stream()
            .filter(element ->
                element.isDisplayed()
            )
            .count();
    }

    public AdminLoginPage logout() {

        clickElement(logoutLink);

        AdminLoginPage loginPage =
                new AdminLoginPage(driver);

        loginPage.waitForLoginPage();

        return loginPage;
    }

    private void openMenu(
            String parentMenuId,
            String childRoute) {

        By parentMenu = By.cssSelector(
            "#" + parentMenuId + " > a"
        );

        By childMenu = By.cssSelector(
            "#" + parentMenuId
            + " a[href*='" + childRoute + "']"
        );

        boolean childVisible =
            driver.findElements(childMenu)
                .stream()
                .anyMatch(element ->
                    element.isDisplayed()
                );

        if (!childVisible) {

            clickElement(parentMenu);
        }

        clickElement(childMenu);
    }

    public AdminProductsPage navigateToProducts() {

        openMenu(
            "menu-catalog",
            "catalog/product"
        );

        AdminProductsPage page =
                new AdminProductsPage(driver);

        page.waitForProductsPage();

        return page;
    }

    public AdminCategoriesPage navigateToCategories() {

        openMenu(
            "menu-catalog",
            "catalog/category"
        );

        AdminCategoriesPage page =
                new AdminCategoriesPage(driver);

        page.waitForCategoriesPage();

        return page;
    }

    public AdminCustomersPage navigateToCustomers() {

        openMenu(
            "menu-customer",
            "customer/customer"
        );

        AdminCustomersPage page =
                new AdminCustomersPage(driver);

        page.waitForCustomersPage();

        return page;
    }

    public AdminOrdersPage navigateToOrders() {

        openMenu(
            "menu-sale",
            "sale/order"
        );

        AdminOrdersPage page =
                new AdminOrdersPage(driver);

        page.waitForOrdersPage();

        return page;
    }
}
