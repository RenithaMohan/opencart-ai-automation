
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminProductsPage extends BasePage {

    private final By heading =
            By.cssSelector(".page-header h1");

    private final By addNewButton =
            By.cssSelector(
                ".page-header a[href*='catalog/product/add']"
            );

    private final By productNameFilter =
            By.id("input-name");

    private final By filterButton =
            By.id("button-filter");

    private final By productRows =
            By.cssSelector(
                "#form-product table tbody tr"
            );

    private final By successMessage =
            By.cssSelector(".alert-success");

    public AdminProductsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForProductsPage() {

        WaitUtils.waitForUrlContains(
            driver, "catalog/product"
        );

        WaitUtils.waitForVisibility(
            driver, productNameFilter
        );
    }

    public String getPageHeading() {
        return getElementText(heading);
    }

    public AdminProductFormPage clickAddNew() {

        clickElement(addNewButton);

        AdminProductFormPage form =
                new AdminProductFormPage(driver);

        form.waitForProductForm();

        return form;
    }

    public void filterByProductName(String productName) {

        enterText(productNameFilter, productName);

        clickElement(filterButton);

        waitForProductsPage();
    }

    private WebElement findProductRow(String productName) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(productRows)) {

                var cells = row.findElements(
                    By.tagName("td")
                );

                if (cells.size() >= 7
                        && cells.get(2)
                            .getText()
                            .trim()
                            .equals(productName)) {

                    return row;
                }
            }

            return null;
        });
    }

    public boolean isProductPresent(String productName) {

        return driver.findElements(productRows)
            .stream()
            .anyMatch(row -> {

                var cells = row.findElements(
                    By.tagName("td")
                );

                return cells.size() >= 7
                    && cells.get(2)
                        .getText()
                        .trim()
                        .equals(productName);
            });
    }

    public String getProductStatus(String productName) {

        return findProductRow(productName)
            .findElements(By.tagName("td"))
            .get(6)
            .getText()
            .trim();
    }

    public AdminProductFormPage editProduct(String productName) {

        WebElement row = findProductRow(productName);

        row.findElement(
            By.cssSelector(
                "a[href*='catalog/product/edit']"
            )
        ).click();

        AdminProductFormPage form =
                new AdminProductFormPage(driver);

        form.waitForProductForm();

        return form;
    }

    public String getSuccessMessage() {
        return getElementText(successMessage);
    }
}
