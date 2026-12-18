package com.opencart.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;

import com.opencart.utils.JavaScriptUtils;
import com.opencart.utils.WaitUtils;
import com.opencart.utils.WishlistNotificationUtils;

public class ProductDetailsPage extends BasePage {

    // Locators

    private final By productHeading =
        By.cssSelector("#content h1");

    private final By regularPrice =
        By.cssSelector(
            "#content .price-new, "
            + "#content ul.list-unstyled h2"
        );

    private final By availabilityText =
        By.xpath(
            "//*[@id='content']//li"
            + "[starts-with(normalize-space(),"
            + "'Availability:')]"
        );

    private final By descriptionTab =
        By.cssSelector("a[href='#tab-description']");

    private final By productDescription =
        By.id("tab-description");

    private final By productImages =
        By.cssSelector(
            "#content .thumbnails img, "
            + "#content .image img"
        );

    private final By quantityInput =
        By.id("input-quantity");

    private final By addToCartButton =
        By.id("button-cart");
    
    private final By addToWishlistButton =
            By.xpath("//*[@id='content']//button"
                    + "[.//i[contains(@class,'fa-heart')]]");
    
    private final By cartQuantityInput =
            By.id("input-quantity");


    // Constructor

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }


    // Wait for product details page

    public void waitForProductDetailsPage() {

        WaitUtils.waitForUrlContains(
            driver, "product/product"
        );

        WaitUtils.waitForVisibility(
            driver, productHeading
        );

        WaitUtils.waitForVisibility(
            driver, quantityInput
        );
    }


    // Verify product details page

    public boolean isProductDetailsPageDisplayed() {

        return driver.getCurrentUrl()
                .contains("product/product")
            && isElementDisplayed(productHeading)
            && isElementDisplayed(quantityInput);
    }


    // Get product name

    public String getProductName() {

        return getElementText(productHeading);
    }


    // Get product price

    public String getProductPrice() {

        return getElementText(regularPrice);
    }


    // Get product availability

    public String getProductAvailability() {

        return getElementText(availabilityText)
            .replaceFirst(
                "(?i)^Availability:\\s*",
                ""
            )
            .trim();
    }


    // Get product description

    public String getProductDescription() {

        if (!driver.findElements(descriptionTab).isEmpty()) {

            JavaScriptUtils.scrollAndClick(
                driver, descriptionTab
            );
        }

        WaitUtils.waitForVisibility(
            driver, productDescription
        );

        return getElementText(productDescription);
    }

    // Verify product image is loaded

    public boolean isProductImageLoaded() {

        JavascriptExecutor js =
            (JavascriptExecutor) driver;

        return WaitUtils.getWait(driver)
            .until(currentDriver -> {

                List<WebElement> images =
                    currentDriver.findElements(
                        productImages
                    );

                for (WebElement image : images) {

                    if (!image.isDisplayed()) {

                        continue;
                    }

                    Object loaded = js.executeScript(
                        "return arguments[0].complete "
                        + "&& arguments[0].naturalWidth > 0;",
                        image
                    );

                    if (Boolean.TRUE.equals(loaded)) {

                        return true;
                    }
                }

                return false;
            });
    }


    // Get product quantity

    public String getQuantity() {

        return WaitUtils.waitForVisibility(
            driver, quantityInput
        ).getDomProperty("value");
    }


    // Enter product quantity

    public void enterQuantity(String quantity) {

        enterText(quantityInput, quantity);
    }


    // Verify Add to Cart button visibility

    public boolean isAddToCartButtonDisplayed() {

        return isElementDisplayed(addToCartButton);
    }


    // Verify Add to Cart button is enabled

    public boolean isAddToCartButtonEnabled() {

        return WaitUtils.waitForVisibility(
            driver, addToCartButton
        ).isEnabled();
    }
    

public boolean isAddToWishlistButtonDisplayed() {

    return isElementDisplayed(addToWishlistButton);
}

public boolean isAddToWishlistButtonEnabled() {

    return waitForElementVisible(addToWishlistButton)
        .isEnabled();
}

public String addProductToWishlist() {

    clickElement(addToWishlistButton);

    return WishlistNotificationUtils
        .waitForWishlistNotification(driver);
}

public void setProductQuantity(int quantity) {

    enterText(
        cartQuantityInput,
        String.valueOf(quantity)
    );
}

public void addProductToCart(int quantity) {

    setProductQuantity(quantity);

    clickElement(addToCartButton);
}

}