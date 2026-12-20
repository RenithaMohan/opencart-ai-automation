
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminCategoriesPage extends BasePage {

    private final By heading =
            By.cssSelector(".page-header h1");

    private final By addNewButton =
            By.cssSelector(
                ".page-header a[href*='catalog/category/add']"
            );

    private final By categoryRows =
            By.cssSelector(
                "#form-category table tbody tr"
            );

    private final By nextPage =
            By.cssSelector(
                ".pagination a"
            );

    private final By successMessage =
            By.cssSelector(".alert-success");

    public AdminCategoriesPage(WebDriver driver) {
        super(driver);
    }

    public void waitForCategoriesPage() {

        WaitUtils.waitForUrlContains(
            driver, "catalog/category"
        );

        WaitUtils.waitForVisibility(
            driver, heading
        );
    }

    public AdminCategoryFormPage clickAddNew() {

        clickElement(addNewButton);

        AdminCategoryFormPage page =
                new AdminCategoryFormPage(driver);

        page.waitForCategoryForm();

        return page;
    }

    public boolean isCategoryOnCurrentPage(
            String categoryName) {

        return driver.findElements(categoryRows)
            .stream()
            .anyMatch(row -> {

                var cells = row.findElements(
                    By.tagName("td")
                );

                return cells.size() >= 3
                    && cells.get(1)
                        .getText()
                        .trim()
                        .equals(categoryName);
            });
    }

    public boolean findCategory(
            String categoryName) {

        for (int page = 0; page < 100; page++) {

            if (isCategoryOnCurrentPage(categoryName)) {
                return true;
            }

            var next = driver.findElements(nextPage)
                .stream()
                .filter(element ->
                    element.getText()
                        .trim()
                        .equals(">")
                )
                .findFirst();

            if (next.isEmpty()) {
                return false;
            }

            String previousUrl = driver.getCurrentUrl();

            next.get().click();

            WaitUtils.getWait(driver).until(
                currentDriver ->
                    !currentDriver.getCurrentUrl()
                        .equals(previousUrl)
            );

            waitForCategoriesPage();
        }

        throw new IllegalStateException(
            "Category pagination limit reached"
        );
    }

    public String getSuccessMessage() {
        return getElementText(successMessage);
    }
}
