package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.opencart.utils.JavaScriptUtils;

public class HomePage extends BasePage {

    // Locators

	private final By myAccountLink =
			  By.xpath("//*[@id=\"top\"]/div/div/div[2]/ul/li[2]/div/span/i[2]");

    private final By loginLink =
            By.linkText("Login");

    private final By registerLink =
            By.linkText("Register");

    private final By searchInput =
            By.name("search");

    private final By searchButton =
    		By.xpath("//button[@type='submit' and contains(@class,'btn-light')]");

    private final By headerWishlistLink =
    	    By.id("wishlist-total");
    
    private final By shoppingCartLink =
            By.cssSelector(
                "#top-links a[href*='checkout/cart']"
            );

    private final By cartHeader =
            By.id("cart-total");
    
    private final By cartQuantityInput =
            By.id("input-quantity");

    private final By addToCartButton =
            By.id("button-cart");
    
    // Constructor

    public HomePage(WebDriver driver) {

        super(driver);
    }

    // Verify home page

    public boolean isHomePageDisplayed() {

        return isElementDisplayed(myAccountLink)
                && isElementDisplayed(searchInput);
    }

    // Click My Account

    public void clickMyAccount() {

        clickElement(myAccountLink);
    }

    // Navigate to Login page

    public LoginPage navigateToLoginPage() {

        clickMyAccount();

        clickElement(loginLink);

        return new LoginPage(driver);
    }

    // Navigate to Registration page

    public RegistrationPage navigateToRegistrationPage() {

        clickMyAccount();

        clickElement(registerLink);

        return new RegistrationPage(driver);
    }
    

    // Enter product name

    public void enterSearchText(String productName) {

        enterText(searchInput, productName);
    }

    // Click Search button

    public void clickSearchButton() {

        clickElement(searchButton);
    }

    // Search for a product

    public String getSearchText() {

        return waitForElementVisible(searchInput)
            .getDomProperty("value");
    }

    public SearchResultsPage searchProduct(
            String productName) {

        enterSearchText(productName);

        clickSearchButton();

        return new SearchResultsPage(driver);
    }
    

    public WishlistPage navigateToWishlistPage() {

        JavaScriptUtils.scrollAndClick(
                driver, By.id("wishlist-total")
        );

        return new WishlistPage(driver);
    }

public String getWishlistHeaderText() {

    return getElementText(headerWishlistLink);
}

public int getWishlistCount() {

    String headerText =
        getWishlistHeaderText();

    java.util.regex.Matcher matcher =
        java.util.regex.Pattern
            .compile("\\((\\d+)\\)")
            .matcher(headerText);

    if (!matcher.find()) {

        throw new IllegalStateException(
            "Unable to identify wishlist count: "
            + headerText
        );
    }

    return Integer.parseInt(matcher.group(1));
}

public ShoppingCartPage navigateToShoppingCart() {

    clickElement(shoppingCartLink);

    ShoppingCartPage cartPage =
            new ShoppingCartPage(driver);

    cartPage.waitForCartPage();

    return cartPage;
}

public String getCartHeaderText() {

    return getElementText(cartHeader);
}

}