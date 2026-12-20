
package com.opencart.tests.e2e;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.factory
    .IndependentBrowserFactory;

import com.opencart.models.OrderItem;
import com.opencart.models.OrderSnapshot;
import com.opencart.models.ProductData;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.OrderAssertionUtils;

import com.opencart.workflows.CustomerWorkflow;
import com.opencart.workflows.AdminWorkflow;

public class EndToEndTest extends BaseTest {

    @Test(
        groups = {"e2e", "regression"},
        dataProvider = "e2eData",
        dataProviderClass =
            DataProviderUtils.class
    )
    public void verifyEndToEndBusinessWorkflow(
            Map<String, String> data) {

        AdminTestUtils.requireLocalEnvironment();

        String testCaseId =
            data.get("TestCaseID");

        String scenario =
            data.get("Scenario");

        String productName =
            data.get("ProductName");

        int quantity =
            Integer.parseInt(
                data.get("Quantity")
            );

        System.out.println(
            "Executing E2E scenario: "
            + testCaseId
        );

        CustomerWorkflow customer =
            new CustomerWorkflow(
                getDriver()
            );

        switch (scenario) {

            case "PURCHASE",
                 "MULTIPLE_QUANTITY" ->

                verifyPurchase(
                    customer,
                    productName,
                    quantity
                );

            case "WISHLIST_PURCHASE" ->

                verifyWishlistPurchase(
                    customer,
                    productName
                );

            case "MULTIPLE_PRODUCTS" ->

                verifyMultipleProducts(

                    customer,

                    productName,

                    data.get("SecondProduct"),

                    quantity
                );

            case "ADMIN_PRODUCT_PURCHASE" ->

                verifyAdminProductPurchase(

                    customer,

                    new BigDecimal(
                        data.get("ExpectedPrice")
                    ),

                    quantity
                );

            case "PRICE_UPDATE" ->

                verifyAdminPriceUpdate(

                    customer,

                    new BigDecimal(
                        data.get("ExpectedPrice")
                    )
                );

            case "ADMIN_ORDER_VALIDATION" ->

                verifyAdminOrder(

                    customer,

                    productName,

                    quantity
                );

            case "ORDER_STATUS_UPDATE" ->

                verifyOrderStatusUpdate(

                    customer,

                    productName,

                    quantity,

                    data.get("TargetStatus")
                );

            case "ORDER_PERSISTENCE" ->

                verifyOrderPersistence(

                    customer,

                    productName,

                    quantity
                );

            case "CUSTOMER_ISOLATION" ->

                verifyCustomerIsolation(

                    customer,

                    productName,

                    quantity
                );

            default ->

                Assert.fail(
                    "Unsupported scenario: "
                    + scenario
                );
        }
    }

    // Add the methods from Sections 59–68 here.
    

private OrderSnapshot purchaseProduct(

        CustomerWorkflow customer,

        String productName,

        int quantity) {

    Set<String> previousIds =
        customer.captureOrderIds();

    customer.addProductToCart(

        productName,

        quantity
    );

    OrderSnapshot order =
        customer.placeOrder(previousIds);

    Assert.assertEquals(
        order.items().size(),
        1,
        "Unexpected products in order"
    );

    OrderAssertionUtils.assertProductQuantity(

        order,

        productName,

        quantity
    );

    OrderItem item =
        OrderAssertionUtils.findUniqueItem(

            order,

            productName
        );

    OrderAssertionUtils.assertLineTotal(item);

    return order;
}


private void verifyPurchase(

        CustomerWorkflow customer,

        String productName,

        int quantity) {

    customer.registerAndLogin();

    OrderSnapshot order =
        purchaseProduct(

            customer,

            productName,

            quantity
        );

    Assert.assertFalse(
        order.orderId().isBlank()
    );

    Assert.assertTrue(
        order.grandTotal().signum() > 0
    );
}



private void verifyWishlistPurchase(

        CustomerWorkflow customer,

        String productName) {

    customer.registerAndLogin();

    Set<String> previousIds =
        customer.captureOrderIds();

    customer.moveWishlistProductToCart(
        productName
    );

    OrderSnapshot order =
        customer.placeOrder(previousIds);

    Assert.assertEquals(
        order.items().size(),
        1
    );

    OrderAssertionUtils.assertProductQuantity(

        order,

        productName,

        1
    );
}



private void verifyMultipleProducts(

        CustomerWorkflow customer,

        String firstProduct,

        String secondProduct,

        int quantity) {

    Assert.assertNotEquals(

        firstProduct,

        secondProduct,

        "Products must be different"
    );

    customer.registerAndLogin();

    Set<String> previousIds =
        customer.captureOrderIds();

    customer.addProductToCart(

        firstProduct,

        quantity
    );

    customer.addProductToCart(

        secondProduct,

        1
    );

    OrderSnapshot order =
        customer.placeOrder(previousIds);

    Assert.assertEquals(
        order.items().size(),
        2
    );

    OrderAssertionUtils.assertProductQuantity(

        order,

        firstProduct,

        quantity
    );

    OrderAssertionUtils.assertProductQuantity(

        order,

        secondProduct,

        1
    );

    for (OrderItem item : order.items()) {

        OrderAssertionUtils.assertLineTotal(
            item
        );
    }
}


private void withAdminBrowser(

        java.util.function.Consumer
            <AdminWorkflow> action) {

    WebDriver adminDriver =
        IndependentBrowserFactory.createBrowser(

            ConfigReader.getProperty(
                "browser"
            )
        );

    try {

        AdminWorkflow admin =
            new AdminWorkflow(adminDriver);

        admin.login();

        action.accept(admin);

    } finally {

        adminDriver.quit();
    }
}


private void verifyAdminProductPurchase(

        CustomerWorkflow customer,

        BigDecimal expectedPrice,

        int quantity) {

    customer.registerAndLogin();

    withAdminBrowser(admin -> {

        ProductData product =
            admin.createPurchasableProduct(

                expectedPrice,

                Math.max(25, quantity)
            );

        BigDecimal storefrontPrice =
            customer.getStorefrontPrice(
                product.name()
            );

        Assert.assertEquals(

            storefrontPrice.compareTo(
                expectedPrice
            ),

            0,

            "Storefront product price mismatch"
        );

        OrderSnapshot customerOrder =
            purchaseProduct(

                customer,

                product.name(),

                quantity
            );

        OrderItem purchasedItem =
            OrderAssertionUtils.findUniqueItem(

                customerOrder,

                product.name()
            );

        Assert.assertEquals(

            purchasedItem.unitPrice()
                .compareTo(expectedPrice),

            0,

            "Purchased product price mismatch"
        );

        OrderSnapshot adminOrder =
            admin.readOrder(
                customerOrder.orderId()
            );

        OrderAssertionUtils.assertMatchingOrders(

            customerOrder,

            adminOrder
        );
    });
}



private void verifyAdminPriceUpdate(

        CustomerWorkflow customer,

        BigDecimal expectedPrice) {

    BigDecimal originalPrice =
        new BigDecimal("100.00");

    Assert.assertNotEquals(

        originalPrice.compareTo(expectedPrice),

        0,

        "Updated price must differ"
    );

    withAdminBrowser(admin -> {

        ProductData product =
            admin.createPurchasableProduct(

                originalPrice,

                25
            );

        Assert.assertEquals(

            customer.getStorefrontPrice(
                product.name()
            ).compareTo(originalPrice),

            0
        );

        admin.updateProductPrice(

            product.name(),

            expectedPrice
        );

        BigDecimal actualPrice =
            customer.getStorefrontPrice(
                product.name()
            );

        Assert.assertEquals(

            actualPrice.compareTo(
                expectedPrice
            ),

            0,

            "Updated price not reflected"
        );
    });
}

private void verifyAdminOrder(

        CustomerWorkflow customer,

        String productName,

        int quantity) {

    customer.registerAndLogin();

    OrderSnapshot customerOrder =
        purchaseProduct(

            customer,

            productName,

            quantity
        );

    withAdminBrowser(admin -> {

        OrderSnapshot adminOrder =
            admin.readOrder(
                customerOrder.orderId()
            );

        OrderAssertionUtils.assertMatchingOrders(

            customerOrder,

            adminOrder
        );
    });
}



private void verifyOrderStatusUpdate(

        CustomerWorkflow customer,

        String productName,

        int quantity,

        String targetStatus) {

    customer.registerAndLogin();

    OrderSnapshot order =
        purchaseProduct(

            customer,

            productName,

            quantity
        );

    String initialStatus =
        customer.getOrderStatus(
            order.orderId()
        );

    Assert.assertNotEquals(

        initialStatus,

        targetStatus,

        "Order already has target status"
    );

    withAdminBrowser(admin -> {

        admin.updateOrderStatus(

            order.orderId(),

            targetStatus
        );

        String actualStatus =
            customer.getOrderStatus(
                order.orderId()
            );

        Assert.assertEquals(

            actualStatus,

            targetStatus,

            "Customer order status mismatch"
        );
    });
}


private void verifyOrderPersistence(

        CustomerWorkflow customer,

        String productName,

        int quantity) {

    CustomerTestUtils.Customer account =
        customer.registerAndLogin();

    OrderSnapshot originalOrder =
        purchaseProduct(

            customer,

            productName,

            quantity
        );

    customer.relogin(account);

    OrderSnapshot savedOrder =
        customer.readOrder(
            originalOrder.orderId()
        );

    OrderAssertionUtils.assertMatchingOrders(

        originalOrder,

        savedOrder
    );
}

private void verifyCustomerIsolation(

        CustomerWorkflow customer,

        String productName,

        int quantity) {

    CustomerTestUtils.Customer firstCustomer =
        customer.registerAndLogin();

    OrderSnapshot order =
        purchaseProduct(

            customer,

            productName,

            quantity
        );

    CustomerTestUtils.Customer secondCustomer =
        customer.registerAndLogin();

    Assert.assertNotEquals(

        firstCustomer.email(),

        secondCustomer.email()
    );

    Assert.assertFalse(

        customer.openOrderHistory()
            .containsOrder(order.orderId()),

        "Another customer's order is visible"
    );

    customer.relogin(firstCustomer);

    Assert.assertTrue(

        customer.openOrderHistory()
            .containsOrder(order.orderId()),

        "Original customer's order missing"
    );
}



}
