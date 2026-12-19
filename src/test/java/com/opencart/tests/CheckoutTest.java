
package com.opencart.tests;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.models.AddressData;

import com.opencart.pages.CheckoutPage;
import com.opencart.pages.OrderSuccessPage;
import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.OrderDetailsPage;
import com.opencart.pages.ShoppingCartPage;

import com.opencart.utils.ConfigReader;
import com.opencart.utils.CheckoutTestUtils;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.TestDataUtils;
import com.opencart.utils.PriceUtils;

public class CheckoutTest extends BaseTest {

    private static final String PRODUCT =
            "MacBook";

    private CheckoutPage prepareCheckout() {

        CheckoutTestUtils.createLoggedInCustomer(
            getDriver()
        );

        return CheckoutTestUtils.openCheckout(
            getDriver(),
            PRODUCT,
            1
        );
    }

    private AddressData getAddress(
            Map<String, String> data) {

        return new AddressData(
            data.get("FirstName"),
            data.get("LastName"),
            "QA Test",
            data.get("Address1"),
            "",
            data.get("City"),
            data.get("Postcode"),
            data.get("Country"),
            data.get("Region")
        );
    }

    private void assertPriceEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message) {

        Assert.assertEquals(
            actual.compareTo(expected),
            0,
            message + " | Expected: " + expected
                    + " | Actual: " + actual
        );
    }

    private WebDriverWait createWait() {

        return new WebDriverWait(
            getDriver(),
            Duration.ofSeconds(
                ConfigReader.getIntProperty(
                    "explicitWait"
                )
            )
        );
    }

    // Add the following test methods here.

@Test(
    groups = {
        "smoke",
        "sanity",
        "regression",
        "checkout"
    },
    dataProvider = "checkoutSmokeData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyRegisteredCheckout(
        Map<String, String> data) {

    CheckoutTestUtils.createLoggedInCustomer(
        getDriver()
    );

    String product =
            data.get("ProductName");

    int quantity = Integer.parseInt(
        data.get("Quantity")
    );

    CheckoutPage checkoutPage =
            CheckoutTestUtils.openCheckout(
                getDriver(),
                product,
                quantity
            );

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        getAddress(data)
    );

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        data.get("ShippingMethod")
    );

    Assert.assertEquals(
        data.get("ExpectedResult"),
        "SUCCESS"
    );

    Assert.assertTrue(
        "TRUE".equalsIgnoreCase(
            data.get("AcceptTerms")
        ),
        "Positive checkout requires accepted terms"
    );

    CheckoutTestUtils.completePaymentMethod(
        checkoutPage,
        data.get("PaymentMethod")
    );

    Assert.assertEquals(
        checkoutPage.getConfirmationQuantity(
            product
        ),
        quantity
    );

    OrderSuccessPage successPage =
            checkoutPage.confirmOrder();

    Assert.assertTrue(
        successPage.isOrderSuccessful(),
        "Order placement failed"
    );
}


@Test(groups = {"regression", "checkout"})
public void verifyGuestCheckout() {

    CheckoutPage checkoutPage =
            CheckoutTestUtils.openCheckout(
                getDriver(),
                PRODUCT,
                1
            );

    createWait().until(driver ->
        driver.findElements(
            By.id("button-account")
        ).stream().anyMatch(
            element -> element.isDisplayed()
        )
    );

    if (!checkoutPage.isGuestCheckoutAvailable()) {

        throw new SkipException(
            "Guest checkout is not available"
        );
    }

    checkoutPage.selectGuestCheckout();

    checkoutPage.enterGuestDetails(
        CheckoutTestUtils.createTestAddress(),
        TestDataUtils.generateUniqueEmail(),
        "9876500001"
    );

    checkoutPage.useSameGuestShippingAddress();

    checkoutPage.continueGuestCheckout();

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        "flat.flat"
    );

    CheckoutTestUtils.completePaymentMethod(
        checkoutPage,
        "cod"
    );

    Assert.assertEquals(
        checkoutPage.getConfirmationQuantity(
            PRODUCT
        ),
        1
    );

    OrderSuccessPage successPage =
            checkoutPage.confirmOrder();

    Assert.assertTrue(
        successPage.isOrderSuccessful()
    );
}


@Test(
    groups = {"regression", "checkout"},
    dataProvider = "checkoutNegativeData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyMandatoryAddressFields(
        Map<String, String> data) {

    System.out.println(
        "Executing: " + data.get("TestCaseID")
    );

    CheckoutTestUtils.createLoggedInCustomer(
        getDriver()
    );

    CheckoutPage checkoutPage =
            CheckoutTestUtils.openCheckout(
                getDriver(),
                data.get("ProductName"),
                Integer.parseInt(
                    data.get("Quantity")
                )
            );

    Assert.assertEquals(
        data.get("ExpectedResult"),
        "ADDRESS_REJECTED"
    );

    checkoutPage.enterBillingAddress(
        getAddress(data)
    );

    checkoutPage.continueBillingAddress();

    String errorField =
            data.get("ErrorField");

    String actualError =
            checkoutPage.getBillingFieldError(
                errorField
            );

    Assert.assertTrue(
        actualError.toLowerCase().contains(
            data.get("ExpectedMessage")
                .toLowerCase()
        ),
        "Incorrect validation: " + actualError
    );

    Assert.assertFalse(
        checkoutPage.isShippingAddressSectionVisible(),
        "Invalid billing address allowed progression"
    );
}


@Test(groups = {"regression", "checkout"})
public void verifyCountryRegionDependency() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    checkoutPage.enterBillingAddress(
        CheckoutTestUtils.createTestAddress()
    );

    Select country = new Select(
        getDriver().findElement(
            By.id("input-payment-country")
        )
    );

    Select region = new Select(
        getDriver().findElement(
            By.id("input-payment-zone")
        )
    );

    Assert.assertEquals(
        country.getFirstSelectedOption()
            .getText(),
        "India"
    );

    Assert.assertEquals(
        region.getFirstSelectedOption()
            .getText(),
        "Karnataka"
    );

    country.selectByVisibleText(
        "United States"
    );

    createWait().until(driver ->
        new Select(
            driver.findElement(
                By.id("input-payment-zone")
            )
        ).getOptions().stream().anyMatch(
            option -> option.getText()
                .equals("California")
        )
    );

    Select updatedRegion = new Select(
        getDriver().findElement(
            By.id("input-payment-zone")
        )
    );

    Assert.assertFalse(
        updatedRegion.getOptions()
            .stream()
            .anyMatch(option ->
                option.getText()
                    .equals("Karnataka")
            )
    );

    updatedRegion.selectByVisibleText(
        "California"
    );

    Assert.assertEquals(
        updatedRegion.getFirstSelectedOption()
            .getText(),
        "California"
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyExistingBillingAddress() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    checkoutPage.enterBillingAddress(
        CheckoutTestUtils.createTestAddress()
    );

    checkoutPage.continueBillingAddress();

    createWait().until(driver ->
        checkoutPage.isShippingAddressSectionVisible()
    );

    getDriver().get(
        ConfigReader.getProperty("baseUrl")
        + "index.php?route=checkout/checkout"
    );

    checkoutPage.waitForCheckoutPage();

    createWait().until(driver ->
        checkoutPage.hasExistingBillingAddress()
    );

    Assert.assertTrue(
        checkoutPage.hasExistingBillingAddress()
    );

    Select addresses = new Select(
        getDriver().findElement(
            By.cssSelector(
                "#collapse-payment-address " +
                "select[name='address_id']"
            )
        )
    );

    String savedAddress = addresses.getOptions()
            .stream()
            .map(option -> option.getText())
            .filter(text ->
                text.contains("100 Test Street")
            )
            .findFirst()
            .orElseThrow();

    checkoutPage.selectExistingBillingAddress(
        savedAddress
    );

    checkoutPage.continueBillingAddress();

    createWait().until(driver ->
        checkoutPage.isShippingAddressSectionVisible()
    );
}

@Test(groups = {"sanity", "regression", "checkout"})
public void verifySameBillingShippingAddress() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    checkoutPage.enterBillingAddress(
        CheckoutTestUtils.createTestAddress()
    );

    checkoutPage.continueBillingAddress();

    checkoutPage.selectBillingAsShippingAddress();

    Select addressDropdown = new Select(
        getDriver().findElement(
            By.cssSelector(
                "#collapse-shipping-address " +
                "select[name='address_id']"
            )
        )
    );

    Assert.assertTrue(
        addressDropdown.getFirstSelectedOption()
            .getText()
            .contains("100 Test Street")
    );

    checkoutPage.continueShippingAddress();

    Assert.assertFalse(
        checkoutPage.getAvailableShippingMethods()
            .isEmpty()
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyDifferentShippingAddress() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    checkoutPage.enterBillingAddress(
        CheckoutTestUtils.createTestAddress()
    );

    checkoutPage.continueBillingAddress();

    AddressData shippingAddress =
            new AddressData(
                "Demo",
                "Customer",
                "QA Test",
                "200 Delivery Test Street",
                "",
                "Bengaluru",
                "560002",
                "India",
                "Karnataka"
            );

    checkoutPage.enterDifferentShippingAddress(
        shippingAddress
    );

    checkoutPage.continueShippingAddress();

    Assert.assertFalse(
        checkoutPage.getAvailableShippingMethods()
            .isEmpty()
    );

    // Reopen checkout to verify the saved
    // shipping address is available.
    getDriver().get(
        ConfigReader.getProperty("baseUrl")
        + "index.php?route=checkout/checkout"
    );

    checkoutPage.waitForCheckoutPage();

    Select billingAddresses = new Select(
        createWait().until(
            org.openqa.selenium.support.ui
                .ExpectedConditions
                .visibilityOfElementLocated(
                    By.cssSelector(
                        "#collapse-payment-address " +
                        "select[name='address_id']"
                    )
                )
        )
    );

    String billingAddress =
            billingAddresses.getOptions()
                .stream()
                .map(option -> option.getText())
                .filter(text ->
                    text.contains("100 Test Street")
                )
                .findFirst()
                .orElseThrow();

    checkoutPage.selectExistingBillingAddress(
        billingAddress
    );

    checkoutPage.continueBillingAddress();

    checkoutPage.selectBillingAsShippingAddress();

    Select shippingAddresses = new Select(
        createWait().until(
            org.openqa.selenium.support.ui
                .ExpectedConditions
                .visibilityOfElementLocated(
                    By.cssSelector(
                        "#collapse-shipping-address " +
                        "select[name='address_id']"
                    )
                )
        )
    );

    Assert.assertTrue(
        shippingAddresses.getOptions()
            .stream()
            .anyMatch(option ->
                option.getText().contains(
                    "200 Delivery Test Street"
                )
            )
    );
}


@Test(groups = {"regression", "checkout"})
public void verifyShippingMethods() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        CheckoutTestUtils.createTestAddress()
    );

    Assert.assertTrue(
        checkoutPage.getAvailableShippingMethods()
            .contains("flat.flat"),
        "Expected Flat Rate shipping is unavailable"
    );

    checkoutPage.selectShippingMethod(
        "flat.flat"
    );

    checkoutPage.continueShippingMethod();

    Assert.assertFalse(
        checkoutPage.getAvailablePaymentMethods()
            .isEmpty()
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyPaymentMethods() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        CheckoutTestUtils.createTestAddress()
    );

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        "flat.flat"
    );

    Assert.assertTrue(
        checkoutPage.getAvailablePaymentMethods()
            .contains("cod"),
        "Expected offline payment method is unavailable"
    );

    CheckoutTestUtils.completePaymentMethod(
        checkoutPage,
        "cod"
    );

    Assert.assertTrue(
        checkoutPage.isConfirmationSectionVisible()
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyTermsAndConditionsRequired() {

    CheckoutPage checkoutPage =
            prepareCheckout();

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        CheckoutTestUtils.createTestAddress()
    );

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        "flat.flat"
    );

    checkoutPage.selectPaymentMethod("cod");

    if (!checkoutPage.hasTermsCheckbox()) {

        throw new SkipException(
            "Terms acceptance is not configured"
        );
    }

    checkoutPage.setTermsAccepted(false);

    checkoutPage.continuePaymentMethod();

    String warning =
            checkoutPage.getPaymentWarning();

    Assert.assertTrue(
        warning.toLowerCase()
            .contains("terms"),
        "Expected terms warning not displayed"
    );

    Assert.assertFalse(
        checkoutPage.isConfirmationSectionVisible(),
        "Checkout progressed without accepting terms"
    );
}

@Test(groups = {"sanity", "regression", "checkout"})
public void verifyOrderProductAndQuantity() {

    CheckoutTestUtils.createLoggedInCustomer(
        getDriver()
    );

    int expectedQuantity = 2;

    CheckoutPage checkoutPage =
            CheckoutTestUtils.openCheckout(
                getDriver(),
                PRODUCT,
                expectedQuantity
            );

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        CheckoutTestUtils.createTestAddress()
    );

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        "flat.flat"
    );

    CheckoutTestUtils.completePaymentMethod(
        checkoutPage,
        "cod"
    );

    Assert.assertEquals(
        checkoutPage.getConfirmationQuantity(
            PRODUCT
        ),
        expectedQuantity
    );

    BigDecimal expectedLineTotal =
            PriceUtils.calculateLineTotal(
                checkoutPage.getConfirmationUnitPrice(
                    PRODUCT
                ),
                expectedQuantity
            );

    assertPriceEquals(
        checkoutPage.getConfirmationLineTotal(
            PRODUCT
        ),
        expectedLineTotal,
        "Order line total mismatch"
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyOrderMonetaryTotals() {

    CheckoutTestUtils.createLoggedInCustomer(
        getDriver()
    );

    ShoppingCartPage cartPage =
            CheckoutTestUtils.addProduct(
                getDriver(),
                PRODUCT,
                2
            );

    BigDecimal cartSubtotal =
            cartPage.getDisplayedSubtotal();

    cartPage.clickCheckout();

    CheckoutPage checkoutPage =
            new CheckoutPage(getDriver());

    checkoutPage.waitForCheckoutPage();

    CheckoutTestUtils.completeBillingAndShipping(
        checkoutPage,
        CheckoutTestUtils.createTestAddress()
    );

    CheckoutTestUtils.completeShippingMethod(
        checkoutPage,
        "flat.flat"
    );

    CheckoutTestUtils.completePaymentMethod(
        checkoutPage,
        "cod"
    );

    BigDecimal checkoutSubtotal =
            checkoutPage.getSummaryAmount(
                "Sub-Total:"
            );

    assertPriceEquals(
        checkoutSubtotal,
        cartSubtotal,
        "Cart and checkout subtotal mismatch"
    );

    BigDecimal shippingCharge =
            checkoutPage.getSummaryAmount(
                "Flat Shipping Rate:"
            );

    // Controlled test configuration:
    // No tax, discounts or other adjustments.

    BigDecimal expectedTotal =
            checkoutSubtotal.add(
                shippingCharge
            );

    assertPriceEquals(
        checkoutPage.getOrderTotal(),
        expectedTotal,
        "Final order total mismatch"
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyEmptyCartCheckoutRestriction() {

    String baseUrl =
            ConfigReader.getProperty(
                "baseUrl"
            );

    getDriver().get(
        baseUrl
        + "index.php?route=checkout/checkout"
    );

    createWait().until(driver ->
        driver.getCurrentUrl()
            .contains("checkout/cart")
    );

    ShoppingCartPage cartPage =
            new ShoppingCartPage(
                getDriver()
            );

    Assert.assertTrue(
        cartPage.isCartEmpty(),
        "Expected empty shopping cart"
    );
}

@Test(groups = {"regression", "checkout"})
public void verifyCartClearedAfterOrder() {

    CheckoutTestUtils.createLoggedInCustomer(
        getDriver()
    );

    OrderSuccessPage successPage =
            CheckoutTestUtils.placeTestOrder(
                getDriver(),
                PRODUCT,
                1
            );

    Assert.assertTrue(
        successPage.isOrderSuccessful()
    );

    getDriver().get(
        ConfigReader.getProperty("baseUrl")
        + "index.php?route=checkout/cart"
    );

    ShoppingCartPage cartPage =
            new ShoppingCartPage(
                getDriver()
            );

    cartPage.waitForCartPage();

    Assert.assertTrue(
        cartPage.isCartEmpty(),
        "Cart was not cleared after order placement"
    );

    Assert.assertEquals(
        cartPage.getUniqueProductCount(),
        0
    );
}


}
