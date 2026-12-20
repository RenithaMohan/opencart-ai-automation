
package com.opencart.tests.admin;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.pages.OrderHistoryPage;

import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminOrdersPage;
import com.opencart.pages.admin.AdminOrderDetailsPage;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.CheckoutTestUtils;
import com.opencart.utils.CustomerTestUtils;

public class AdminOrderTest extends BaseTest {

    private static final String TARGET_STATUS =
            "Processing";

    private AdminOrderDetailsPage openAdminOrder(
            String orderId) {

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminOrdersPage ordersPage =
                dashboard.navigateToOrders();

        ordersPage.filterByOrderId(orderId);

        Assert.assertTrue(
            ordersPage.isOrderPresent(orderId)
        );

        return ordersPage.openOrder(orderId);
    }

    @Test(groups = {
        "sanity",
        "regression",
        "admin",
        "admin-orders"
    })
    public void verifyCustomerOrderInAdmin() {

        AdminTestUtils.TestOrder order =
            AdminTestUtils.createTestOrder(
                getDriver()
            );

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminOrdersPage ordersPage =
                dashboard.navigateToOrders();

        ordersPage.filterByOrderId(
            order.orderId()
        );

        Assert.assertTrue(
            ordersPage.isOrderPresent(
                order.orderId()
            ),
            "Customer order missing in admin"
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-orders"
    })
    public void verifyAdminOrderDetails() {

        AdminTestUtils.TestOrder order =
            AdminTestUtils.createTestOrder(
                getDriver()
            );

        AdminOrderDetailsPage details =
                openAdminOrder(order.orderId());

        String information =
                details.getOrderInformation();

        Assert.assertTrue(
            information.contains(
                order.customer().email()
            ),
            "Customer email missing"
        );

        Assert.assertTrue(
            information.contains("MacBook"),
            "Expected product missing"
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-orders"
    })
    public void verifyOrderStatusUpdate() {

        AdminTestUtils.TestOrder order =
            AdminTestUtils.createTestOrder(
                getDriver()
            );

        AdminOrderDetailsPage details =
                openAdminOrder(order.orderId());

        Assert.assertNotEquals(
            details.getSelectedOrderStatus(),
            TARGET_STATUS,
            "Test order already has target status"
        );

        String comment =
            AdminTestUtils.uniqueName(
                "QA-Status-Update"
            );

        details.updateOrderStatus(
            TARGET_STATUS,
            comment
        );

        getDriver().navigate().refresh();

        details.waitForOrderDetails();

        details.waitForHistoryEntry(
            TARGET_STATUS,
            comment
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-orders"
    })
    public void verifyOrderStatusInStorefront() {

        AdminTestUtils.TestOrder order =
            AdminTestUtils.createTestOrder(
                getDriver()
            );

        OrderHistoryPage history =
            CheckoutTestUtils.openOrderHistory(
                getDriver()
            );

        String initialStatus =
            history.getOrderStatus(
                order.orderId()
            );

        Assert.assertNotEquals(
            initialStatus,
            TARGET_STATUS,
            "Order already has target status"
        );

        AdminOrderDetailsPage details =
                openAdminOrder(order.orderId());

        String comment =
            AdminTestUtils.uniqueName(
                "QA-Integration-Status"
            );

        details.updateOrderStatus(
            TARGET_STATUS,
            comment
        );

        CustomerTestUtils.resetBrowserSession(
            getDriver()
        );

        CustomerTestUtils.loginCustomer(
            getDriver(),
            order.customer()
        );

        history =
            CheckoutTestUtils.openOrderHistory(
                getDriver()
            );

        Assert.assertEquals(
            history.getOrderStatus(
                order.orderId()
            ),
            TARGET_STATUS,
            "Updated status not reflected in storefront"
        );
    }
}
