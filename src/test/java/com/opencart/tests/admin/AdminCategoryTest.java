
package com.opencart.tests.admin;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminCategoriesPage;
import com.opencart.pages.admin.AdminCategoryFormPage;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.DataProviderUtils;

public class AdminCategoryTest extends BaseTest {

    @Test(
        groups = {
            "regression",
            "admin",
            "admin-categories"
        },
        dataProvider = "adminCategoryData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyCategoryManagement(
            Map<String, String> data) {

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminCategoriesPage categoriesPage =
                dashboard.navigateToCategories();

        AdminCategoryFormPage form =
                categoriesPage.clickAddNew();

        String scenario =
                data.get("ExpectedResult");

        String categoryName =
                AdminTestUtils.uniqueName(
                    data.get("CategoryPrefix")
                );

        if ("INVALID_NAME".equals(scenario)) {

            form.fillCategoryForm(
                "",
                "QA Invalid Category"
            );

            form.saveCategory();

            Assert.assertFalse(
                form.getCategoryNameError()
                    .isBlank(),
                "Category name validation missing"
            );

            return;
        }

        form.fillCategoryForm(
            categoryName,
            categoryName
        );

        form.saveCategory();

        categoriesPage.waitForCategoriesPage();

        Assert.assertTrue(
            categoriesPage.getSuccessMessage()
                .contains("Success")
        );

        switch (scenario) {

            case "CREATE":

                Assert.assertTrue(
                    categoriesPage.findCategory(
                        categoryName
                    )
                );

                break;

            case "SEARCH":

                categoriesPage =
                    dashboard.navigateToCategories();

                Assert.assertTrue(
                    categoriesPage.findCategory(
                        categoryName
                    )
                );

                break;

            default:

                Assert.fail(
                    "Unsupported category scenario: "
                    + scenario
                );
        }
    }
}
