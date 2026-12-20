
package com.opencart.tests.admin;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.pages.admin.AdminLoginPage;
import com.opencart.pages.admin.AdminDashboardPage;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.DataProviderUtils;

public class AdminLoginTest extends BaseTest {

    private String resolveUsername(
            String username) {

        if ("VALID_ADMIN".equals(username)) {

            return AdminTestUtils
                    .getAdminUsername();
        }

        return username;
    }

    private String resolvePassword(
            String password) {

        if ("VALID_PASSWORD".equals(password)) {

            return AdminTestUtils
                    .getAdminPassword();
        }

        return password;
    }

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "admin",
            "admin-login"
        },
        dataProvider = "adminLoginSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyValidAdminLogin(
            Map<String, String> data) {

        AdminTestUtils.requireLocalEnvironment();

        AdminLoginPage loginPage =
                new AdminLoginPage(getDriver());

        loginPage.openAdminApplication();

        loginPage.waitForLoginPage();

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed()
        );

        Assert.assertTrue(
            loginPage.isPasswordMasked()
        );

        loginPage.login(

            resolveUsername(data.get("Username")),

            resolvePassword(data.get("Password"))
        );

        AdminDashboardPage dashboard =
            new AdminDashboardPage(getDriver());

        dashboard.waitForDashboard();

        Assert.assertTrue(
            dashboard.isDashboardDisplayed()
        );

        Assert.assertEquals(
            dashboard.getDashboardHeading(),
            "Dashboard"
        );
    }

    @Test(
        groups = {
            "regression",
            "admin",
            "admin-login"
        },
        dataProvider = "adminLoginNegativeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyInvalidAdminLogin(
            Map<String, String> data) {

        AdminTestUtils.requireLocalEnvironment();

        AdminLoginPage loginPage =
                new AdminLoginPage(getDriver());

        loginPage.openAdminApplication();

        loginPage.waitForLoginPage();

        loginPage.login(

            resolveUsername(data.get("Username")),

            resolvePassword(data.get("Password"))
        );

        loginPage.waitForLoginError();

        Assert.assertTrue(
            loginPage.isLoginErrorDisplayed()
        );

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed()
        );

        Assert.assertFalse(
            getDriver().getCurrentUrl()
                .contains("common/dashboard")
        );
    }

    @Test(groups = {
        "sanity",
        "regression",
        "admin",
        "admin-login"
    })
    public void verifyAdminDashboard() {

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        Assert.assertEquals(
            dashboard.getDashboardHeading(),
            "Dashboard"
        );

        Assert.assertTrue(
            dashboard.getDashboardTileCount() > 0,
            "Dashboard tiles are unavailable"
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-login"
    })
    public void verifyAdminLogout() {

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        String protectedUrl =
                getDriver().getCurrentUrl();

        AdminLoginPage loginPage =
                dashboard.logout();

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed()
        );

        getDriver().get(protectedUrl);

        loginPage.waitForLoginPage();

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed(),
            "Protected page accessible after logout"
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-login"
    })
    public void verifyProtectedAdminPage() {

        AdminTestUtils.requireLocalEnvironment();

        String adminUrl =
                ConfigReader.getProperty(
                    "adminUrl"
                );

        getDriver().get(adminUrl);

        getDriver().manage().deleteAllCookies();

        getDriver().get(
            adminUrl
            + "index.php?route=catalog/product"
        );

        AdminLoginPage loginPage =
                new AdminLoginPage(getDriver());

        loginPage.waitForLoginPage();

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed()
        );
    }
}
