
package com.opencart.pages.admin;

import java.math.BigDecimal;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.opencart.models.ProductData;
import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminProductFormPage extends BasePage {

    private final By generalTab =
            By.cssSelector("a[href='#tab-general']");

    private final By dataTab =
            By.cssSelector("a[href='#tab-data']");

    private final By linksTab =
            By.cssSelector("a[href='#tab-links']");

    private final By productName =
            By.cssSelector(
                "#tab-general input[name$='[name]']"
            );

    private final By metaTitle =
            By.cssSelector(
                "#tab-general input[name$='[meta_title]']"
            );

    private final By modelField =
            By.id("input-model");

    private final By priceField =
            By.id("input-price");

    private final By quantityField =
            By.id("input-quantity");

    private final By statusDropdown =
            By.id("input-status");

    private final By saveButton =
            By.cssSelector(
                ".page-header button[form='form-product']"
            );

    public AdminProductFormPage(WebDriver driver) {

        super(driver);
    }

    public void waitForProductForm() {

        waitForElementVisible(generalTab);

        waitForElementVisible(productName);
    }

    public void enterGeneralInformation(
            String name,
            String metaTagTitle) {

        clickElement(generalTab);

        enterText(productName, name);

        enterText(metaTitle, metaTagTitle);
    }

    public void enterProductData(
            ProductData product) {

        clickElement(dataTab);

        enterText(
            modelField,
            product.model()
        );

        enterText(
            priceField,
            product.price().toPlainString()
        );

        enterText(
            quantityField,
            String.valueOf(product.quantity())
        );

        setProductEnabled(product.enabled());
    }

    public void setProductEnabled(
            boolean enabled) {

        clickElement(dataTab);

        Select status = new Select(
            waitForElementVisible(statusDropdown)
        );

        status.selectByValue(
            enabled ? "1" : "0"
        );
    }

    public void updatePrice(
            BigDecimal price) {

        clickElement(dataTab);

        enterText(
            priceField,
            price.toPlainString()
        );
    }

    public void updateQuantity(
            int quantity) {

        clickElement(dataTab);

        enterText(
            quantityField,
            String.valueOf(quantity)
        );
    }

    public BigDecimal getProductPrice() {

        clickElement(dataTab);

        return new BigDecimal(
            waitForElementVisible(priceField)
                .getDomProperty("value")
        );
    }

    public int getProductQuantity() {

        clickElement(dataTab);

        return Integer.parseInt(
            waitForElementVisible(quantityField)
                .getDomProperty("value")
        );
    }

    public void fillProductForm(
            ProductData product) {

        enterGeneralInformation(
            product.name(),
            product.metaTitle()
        );

        enterProductData(product);
    }

    public void saveProduct() {

        clickElement(saveButton);
    }

    public String getProductNameError() {

        By error = By.cssSelector(
            "#tab-general input[name$='[name]']"
            + " ~ .text-danger"
        );

        clickElement(generalTab);

        return getElementText(error);
    }
    
    public void selectDefaultStore() {

        clickElement(linksTab);

        By defaultStore =
            By.cssSelector(
                "#tab-links "
                + "input[name='product_store[]']"
                + "[value='0']"
            );

        WebElement checkbox =
            WaitUtils.waitForClickable(driver, defaultStore);

        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    public void assignCategory(String categoryName) {

        clickElement(linksTab);

        By categoryInput =
            By.id("input-category");

        enterText(
            categoryInput,
            categoryName
        );

        By suggestions =
            By.cssSelector(
                "#input-category + ul.dropdown-menu a"
            );

        WebElement category =
            WaitUtils.getWait(driver).until(currentDriver ->

                currentDriver.findElements(suggestions).stream()

                    .filter(element -> element.isDisplayed())

                    .filter(element ->
                        element.getText()
                            .trim()
                            .equals(categoryName)
                    )

                    .findFirst()
                    .orElse(null)
            );

        category.click();

        By selectedCategories =
            By.cssSelector(
                "#product-category > div"
            );

        WaitUtils.getWait(driver).until(currentDriver ->

            currentDriver.findElements(selectedCategories).stream()

                .anyMatch(element ->
                    element.getText()
                        .trim()
                        .equals(categoryName)
                )
        );
    }
    
}
