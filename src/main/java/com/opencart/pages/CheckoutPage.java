
package com.opencart.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.models.AddressData;
import com.opencart.utils.PriceUtils;
import com.opencart.utils.WaitUtils;

public class CheckoutPage extends BasePage {

    private final By checkoutHeading =
            By.cssSelector("#content h1");

    private final By billingSection =
            By.id("collapse-payment-address");

    private final By shippingAddressSection =
            By.id("collapse-shipping-address");

    private final By shippingMethodSection =
            By.id("collapse-shipping-method");

    private final By paymentMethodSection =
            By.id("collapse-payment-method");

    private final By confirmationSection =
            By.id("collapse-checkout-confirm");

    private final By newBillingAddress =
            By.cssSelector(
                "#collapse-payment-address " +
                "input[name='payment_address'][value='new']"
            );

    private final By existingBillingAddress =
            By.cssSelector(
                "#collapse-payment-address " +
                "input[name='payment_address'][value='existing']"
            );

    private final By billingAddressDropdown =
            By.cssSelector(
                "#collapse-payment-address " +
                "select[name='address_id']"
            );

    private final By billingContinue =
            By.id("button-payment-address");

    private final By shippingContinue =
            By.id("button-shipping-address");

    private final By shippingMethodContinue =
            By.id("button-shipping-method");

    private final By paymentMethodContinue =
            By.id("button-payment-method");

    private final By shippingMethods =
            By.cssSelector(
                "#collapse-shipping-method " +
                "input[name='shipping_method']"
            );

    private final By paymentMethods =
            By.cssSelector(
                "#collapse-payment-method " +
                "input[name='payment_method']"
            );

    private final By termsCheckbox =
            By.cssSelector(
                "#collapse-payment-method " +
                "input[name='agree']"
            );

    private final By confirmOrderButton =
            By.id("button-confirm");

    private final By confirmationRows =
            By.cssSelector(
                "#collapse-checkout-confirm " +
                "table tbody tr"
            );

    public CheckoutPage(WebDriver driver) {

        super(driver);
    }

    // Add the following methods here.
    
    public void waitForCheckoutPage() {

        WaitUtils.waitForUrlContains(
            driver, "checkout/checkout"
        );

        WaitUtils.waitForVisibility(
            driver, checkoutHeading
        );
    }
    
    public boolean isCheckoutPageDisplayed() {

        return getCurrentUrl()
                .contains("checkout/checkout")
            && isElementDisplayed(checkoutHeading);
    }
    
    private boolean hasVisibleElement(By locator) {

        return driver.findElements(locator)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    private void selectRadioIfPresent(By locator) {

        for (WebElement element :
                driver.findElements(locator)) {

            if (element.isDisplayed()
                    && element.isEnabled()) {

                if (!element.isSelected()) {

                    element.click();
                }

                return;
            }
        }
    }

    private void enterOptionalText(
            By locator,
            String value) {

        if (hasVisibleElement(locator)) {

            enterText(locator, value);
        }
    }
    

    private void selectCountryAndRegion(
            String prefix,
            String country,
            String region) {

        By countryLocator =
                By.id(prefix + "country");

        By regionLocator =
                By.id(prefix + "zone");

        Select countryDropdown = new Select(
            waitForElementVisible(countryLocator)
        );

        countryDropdown.selectByVisibleText(country);

        WaitUtils.getWait(driver).until(currentDriver -> {

            try {

                WebElement regionElement =
                        currentDriver.findElement(regionLocator);

                if (!regionElement.isDisplayed()
                        || !regionElement.isEnabled()) {

                    return false;
                }

                Select regionDropdown =
                        new Select(regionElement);

                return regionDropdown.getOptions()
                        .stream()
                        .anyMatch(option ->
                            option.getText().trim()
                                .equals(region)
                        );

            } catch (
                org.openqa.selenium.StaleElementReferenceException e
            ) {

                return false;
            }
        });

        Select regionDropdown = new Select(
            waitForElementVisible(regionLocator)
        );

        regionDropdown.selectByVisibleText(region);
    }


private void enterAddress(
        String prefix,
        AddressData address) {

    enterText(
        By.id(prefix + "firstname"),
        address.firstName()
    );

    enterText(
        By.id(prefix + "lastname"),
        address.lastName()
    );

    enterOptionalText(
        By.id(prefix + "company"),
        address.company()
    );

    enterText(
        By.id(prefix + "address-1"),
        address.address1()
    );

    enterOptionalText(
        By.id(prefix + "address-2"),
        address.address2()
    );

    enterText(
        By.id(prefix + "city"),
        address.city()
    );

    enterText(
        By.id(prefix + "postcode"),
        address.postcode()
    );

    selectCountryAndRegion(
        prefix,
        address.country(),
        address.region()
    );
}


public void enterBillingAddress(
        AddressData address) {

    waitForElementVisible(billingSection);

    selectRadioIfPresent(newBillingAddress);

    enterAddress("input-payment-", address);
}

public void continueBillingAddress() {

    clickElement(billingContinue);
}

public boolean hasExistingBillingAddress() {

    return hasVisibleElement(
        existingBillingAddress
    );
}

public void selectExistingBillingAddress(
        String visibleAddress) {

    clickElement(existingBillingAddress);

    Select addressDropdown = new Select(
        waitForElementVisible(
            billingAddressDropdown
        )
    );

    addressDropdown.selectByVisibleText(
        visibleAddress
    );
}

private By billingFieldError(String field) {

    return By.cssSelector(
        "#input-payment-" + field
        + " ~ .text-danger, "
        + "#error-payment-" + field
    );
}

public boolean hasBillingFieldError(
        String field) {

    return driver.findElements(
            billingFieldError(field)
        ).stream()
        .anyMatch(element ->
            element.isDisplayed()
            && !element.getText().isBlank()
        );
}

public String getBillingFieldError(String field) {

    return WaitUtils.getWait(driver).until(currentDriver -> {

        for (WebElement element :
                currentDriver.findElements(
                    billingFieldError(field)
                )) {

            if (element.isDisplayed()
                    && !element.getText().isBlank()) {

                return element.getText();
            }
        }

        return null;
    });
}

public boolean isShippingAddressSectionVisible() {

    return hasVisibleElement(
        shippingAddressSection
    );
}


public void selectBillingAsShippingAddress() {

    waitForElementVisible(
        shippingAddressSection
    );

    By existingShippingAddress =
            By.cssSelector(
                "#collapse-shipping-address " +
                "input[name='shipping_address']" +
                "[value='existing']"
            );

    selectRadioIfPresent(
        existingShippingAddress
    );
}

public void selectExistingShippingAddress(
        String visibleAddress) {

    selectBillingAsShippingAddress();

    By dropdown = By.cssSelector(
        "#collapse-shipping-address " +
        "select[name='address_id']"
    );

    new Select(
        waitForElementVisible(dropdown)
    ).selectByVisibleText(visibleAddress);
}

public void enterDifferentShippingAddress(
        AddressData address) {

    waitForElementVisible(
        shippingAddressSection
    );

    By newShippingAddress =
            By.cssSelector(
                "#collapse-shipping-address " +
                "input[name='shipping_address']" +
                "[value='new']"
            );

    clickElement(newShippingAddress);

    enterAddress(
        "input-shipping-",
        address
    );
}

public void continueShippingAddress() {

    clickElement(shippingContinue);
}

public List<String> getAvailableShippingMethods() {

    waitForElementVisible(
        shippingMethodSection
    );

    return driver.findElements(shippingMethods)
            .stream()
            .filter(WebElement::isDisplayed)
            .filter(WebElement::isEnabled)
            .map(element ->
                element.getAttribute("value")
            )
            .toList();
}

public void selectShippingMethod(
        String methodValue) {

    By method = By.cssSelector(
        "#collapse-shipping-method " +
        "input[name='shipping_method']" +
        "[value='" + methodValue + "']"
    );

    WebElement radio =
            waitForElementClickable(method);

    if (!radio.isSelected()) {

        radio.click();
    }
}

public void continueShippingMethod() {

    clickElement(shippingMethodContinue);
}

public List<String> getAvailablePaymentMethods() {

    waitForElementVisible(
        paymentMethodSection
    );

    return driver.findElements(paymentMethods)
            .stream()
            .filter(WebElement::isDisplayed)
            .filter(WebElement::isEnabled)
            .map(element ->
                element.getAttribute("value")
            )
            .toList();
}

public void selectPaymentMethod(
        String methodValue) {

    By method = By.cssSelector(
        "#collapse-payment-method " +
        "input[name='payment_method']" +
        "[value='" + methodValue + "']"
    );

    WebElement radio =
            waitForElementClickable(method);

    if (!radio.isSelected()) {

        radio.click();
    }
}

public void continuePaymentMethod() {

    clickElement(paymentMethodContinue);
}

public boolean hasTermsCheckbox() {

    return hasVisibleElement(
        termsCheckbox
    );
}

public void setTermsAccepted(
        boolean accepted) {

    if (!hasTermsCheckbox()) {

        throw new IllegalStateException(
            "Terms checkbox is not available"
        );
    }

    WebElement checkbox =
            waitForElementClickable(
                termsCheckbox
            );

    if (checkbox.isSelected() != accepted) {

        checkbox.click();
    }
}

public String getPaymentWarning() {

    By warning = By.cssSelector(
        "#collapse-payment-method .alert-danger"
    );

    return WaitUtils.getWait(driver).until(currentDriver -> {

        for (WebElement element :
                currentDriver.findElements(warning)) {

            if (element.isDisplayed()
                    && !element.getText().isBlank()) {

                return element.getText();
            }
        }

        return null;
    });
}

public boolean isConfirmationSectionVisible() {

    return hasVisibleElement(
        confirmationSection
    ) && hasVisibleElement(
        confirmOrderButton
    );
}

private WebElement findConfirmationProduct(
        String productName) {

    return WaitUtils.getWait(driver).until(currentDriver -> {

        for (WebElement row :
                currentDriver.findElements(confirmationRows)) {

            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            if (cells.size() >= 5
                    && cells.get(0).getText()
                        .trim()
                        .equalsIgnoreCase(productName)) {

                return row;
            }
        }

        return null;
    });
}

public int getConfirmationQuantity(
        String productName) {

    WebElement row =
            findConfirmationProduct(
                productName
            );

    return Integer.parseInt(
        row.findElements(By.tagName("td"))
            .get(2)
            .getText()
            .trim()
    );
}

public BigDecimal getConfirmationUnitPrice(
        String productName) {

    WebElement row =
            findConfirmationProduct(
                productName
            );

    return PriceUtils.parseCartPrice(
        row.findElements(By.tagName("td"))
            .get(3)
            .getText()
    );
}

public BigDecimal getConfirmationLineTotal(
        String productName) {

    WebElement row =
            findConfirmationProduct(
                productName
            );

    return PriceUtils.parseCartPrice(
        row.findElements(By.tagName("td"))
            .get(4)
            .getText()
    );
}

public BigDecimal getSummaryAmount(
        String label) {

    By amount = By.xpath(
        "//*[@id='collapse-checkout-confirm']" +
        "//tfoot/tr[" +
        "td/strong[normalize-space()='" +
        label + "']]/td[last()]"
    );

    return PriceUtils.parseCartPrice(
        getElementText(amount)
    );
}

public BigDecimal getOrderTotal() {

    return getSummaryAmount("Total:");
}

public void waitForOrderConfirmation() {

    waitForElementVisible(
        confirmationSection
    );

    waitForElementClickable(
        confirmOrderButton
    );
}

public OrderSuccessPage confirmOrder() {

    waitForOrderConfirmation();

    clickElement(confirmOrderButton);

    OrderSuccessPage successPage =
            new OrderSuccessPage(driver);

    successPage.waitForSuccessPage();

    return successPage;
}

public boolean isGuestCheckoutAvailable() {

    By guestOption = By.cssSelector(
        "#collapse-checkout-option " +
        "input[value='guest']"
    );

    return hasVisibleElement(guestOption);
}

public void selectGuestCheckout() {

    By guestOption = By.cssSelector(
        "#collapse-checkout-option " +
        "input[value='guest']"
    );

    clickElement(guestOption);

    clickElement(By.id("button-account"));
}

public void enterGuestDetails(
        AddressData address,
        String email,
        String telephone) {

    enterAddress(
        "input-payment-",
        address
    );

    enterText(
        By.id("input-payment-email"),
        email
    );

    enterText(
        By.id("input-payment-telephone"),
        telephone
    );
}

public void useSameGuestShippingAddress() {

    By sameAddress = By.cssSelector(
        "#collapse-payment-address " +
        "input[name='shipping_address']"
    );

    WebElement checkbox =
            waitForElementClickable(
                sameAddress
            );

    if (!checkbox.isSelected()) {

        checkbox.click();
    }
}

public void continueGuestCheckout() {

    clickElement(By.id("button-guest"));
}

public BigDecimal getConfirmationGrandTotal() {

    By totalRows = By.cssSelector(
        "#collapse-checkout-confirm "
        + "table tfoot tr"
    );

    return WaitUtils.getWait(driver).until(currentDriver -> {

        for (WebElement row :
                currentDriver.findElements(totalRows)) {

            if (!row.isDisplayed()) {
                continue;
            }

            var cells =
                row.findElements(By.tagName("td"));

            if (cells.size() < 2) {
                continue;
            }

            String label =
                cells.get(cells.size() - 2)
                    .getText()
                    .trim();

            if ("Total:".equalsIgnoreCase(label)
                    || "Total".equalsIgnoreCase(label)) {

                return PriceUtils.parsePrice(
                    cells.get(cells.size() - 1)
                        .getText()
                );
            }
        }

        return null;
    });
}

}
