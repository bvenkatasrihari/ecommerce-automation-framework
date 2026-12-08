package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing the SauceDemo shopping cart page.
 */
public class CartPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By cartItems = By.cssSelector(".cart_item");
    private final By cartItemNames = By.cssSelector(".cart_item .inventory_item_name");
    private final By continueShoppingButton = By.id("continue-shopping");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return wait.waitForUrlContains("cart.html")
                && wait.waitForTextPresent(pageTitle, "Your Cart")
                && isDisplayed(pageTitle);
    }

    public int getCartItemCount() {
        wait.waitForTextPresent(pageTitle, "Your Cart");
        return driver.findElements(cartItems).size();
    }

    public List<String> getCartItemNames() {
        wait.waitForTextPresent(pageTitle, "Your Cart");
        List<WebElement> elements = driver.findElements(cartItemNames);
        List<String> names = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public CartPage removeItem(String productName) {
        log.info("Removing item '{}' from cart page", productName);
        By removeBtn = By.xpath("//div[@class='cart_item'][.//div[contains(@class,'inventory_item_name') "
                + "and normalize-space()='" + productName + "']]//button");
        click(removeBtn);
        return this;
    }

    public ProductsPage continueShopping() {
        click(continueShoppingButton);
        wait.waitForUrlContains("inventory.html");
        return new ProductsPage(driver);
    }

    public CheckoutInfoPage proceedToCheckout() {
        click(checkoutButton);
        wait.waitForUrlContains("checkout-step-one.html");
        return new CheckoutInfoPage(driver);
    }
}
