
package com.opencart.utils;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import com.opencart.models.ProductData;

import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.OrderSuccessPage;

import com.opencart.pages.admin.AdminLoginPage;
import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminProductsPage;
import com.opencart.utils.CheckoutTestUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.pages.admin.AdminProductFormPage;

public final class AdminTestUtils {

    private AdminTestUtils() {
    }

    private static String requireEnvironment(
            String variableName) {

        String value =
                System.getenv(variableName);

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                "Missing environment variable: "
                + variableName
            );
        }

        return value;
    }

    public static String getAdminUsername() {

        return requireEnvironment(
            "OPENCART_ADMIN_USERNAME"
        );
    }

    public static String getAdminPassword() {

        return requireEnvironment(
            "OPENCART_ADMIN_PASSWORD"
        );
    }

    public static void requireLocalEnvironment() {

        String[] keys = {
            "baseUrl",
            "adminUrl"
        };

        for (String key : keys) {

            URI uri = URI.create(
                ConfigReader.getProperty(key)
            );

            String host = uri.getHost();

            if (!"localhost".equalsIgnoreCase(host)
                    && !"127.0.0.1".equals(host)) {

                throw new IllegalStateException(
                    "Admin tests require local URLs: "
                    + key
                );
            }
        }
    }
    
    	public static AdminDashboardPage loginAdmin(
    	        WebDriver driver) {

    	    requireLocalEnvironment();

    	    AdminLoginPage loginPage =
    	            new AdminLoginPage(driver);

    	    loginPage.openAdminApplication();

    	    org.openqa.selenium.support.ui.WebDriverWait wait =
    	        new org.openqa.selenium.support.ui.WebDriverWait(
    	            driver,
    	            java.time.Duration.ofSeconds(
    	                ConfigReader.getIntProperty(
    	                    "explicitWait"
    	                )
    	            )
    	        );

    	    wait.until(currentDriver ->

    	        currentDriver.getCurrentUrl()
    	            .contains("common/dashboard")

    	        || currentDriver.findElements(
    	            org.openqa.selenium.By.id(
    	                "input-username"
    	            )
    	        ).stream().anyMatch(
    	            element -> element.isDisplayed()
    	        )
    	    );

    	    if (!driver.getCurrentUrl()
    	            .contains("common/dashboard")) {

    	        loginPage.waitForLoginPage();

    	        loginPage.login(
    	            getAdminUsername(),
    	            getAdminPassword()
    	        );
    	    }

    	    AdminDashboardPage dashboard =
    	            new AdminDashboardPage(driver);

    	    dashboard.waitForDashboard();

    	    Assert.assertTrue(
    	        dashboard.isDashboardDisplayed()
    	    );

    	    return dashboard;
    	}


    public static String uniqueName(
            String prefix) {

        return prefix + "-"
            + UUID.randomUUID()
                .toString()
                .substring(0, 8);
    }

    public static ProductData createProductData() {

        return createProductData(
            "QA-Product",
            new BigDecimal("100.00"),
            25
        );
    }

    public static ProductData createProductData(
            String prefix,
            BigDecimal price,
            int quantity) {

        return new ProductData(

            uniqueName(prefix),

            uniqueName("QA-MODEL"),

            "Synthetic automation product",

            "QA Automation Product",

            price,

            quantity,

            true
        );
    }

    public static AdminProductsPage createProduct(
            AdminDashboardPage dashboard,
            ProductData product) {

        AdminProductsPage productsPage =
                dashboard.navigateToProducts();

        AdminProductFormPage form =
                productsPage.clickAddNew();

        form.fillProductForm(product);

        form.saveProduct();

        productsPage.waitForProductsPage();

        Assert.assertTrue(
            productsPage.getSuccessMessage()
                .contains("Success")
        );

        productsPage.filterByProductName(
            product.name()
        );

        Assert.assertTrue(
            productsPage.isProductPresent(
                product.name()
            )
        );

        return productsPage;
    }

    public record TestOrder(
        CustomerTestUtils.Customer customer,
        String orderId
    ) {
    }

    public static TestOrder createTestOrder(
            WebDriver driver) {

        requireLocalEnvironment();

        CustomerTestUtils.Customer customer =
            CheckoutTestUtils
                .createLoggedInCustomer(driver);

        OrderHistoryPage history =
            CheckoutTestUtils.openOrderHistory(
                driver
            );

        Set<String> previousIds =
                history.getOrderIds();

        OrderSuccessPage success =
            CheckoutTestUtils.placeTestOrder(
                driver,
                "MacBook",
                1
            );

        Assert.assertTrue(
            success.isOrderSuccessful()
        );

        history =
            CheckoutTestUtils.openOrderHistory(
                driver
            );

        String orderId =
            history.waitForNewOrderId(previousIds);

        return new TestOrder(
            customer,
            orderId
        );
    }
  
}
