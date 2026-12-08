package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing an individual SauceDemo product details view.
 */
public class ProductDetailsPage extends BasePage {

    private final By productName = By.cssSelector("[data-test='inventory-item-name']");
    private final By productDescription = By.cssSelector("[data-test='inventory-item-desc']");
    private final By productPrice = By.cssSelector("[data-test='inventory-item-price']");
    private final By addToCartButton = By.cssSelector("button[data-test^='add-to-cart']");
    private final By removeButton = By.cssSelector("button[data-test^='remove']");
    private final By backToProductsButton = By.cssSelector("[data-test='back-to-products']");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(productName) && getCurrentUrl().contains("inventory-item.html");
    }

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public double getProductPrice() {
        return parsePrice(getText(productPrice));
    }

    public ProductDetailsPage addToCart() {
        click(addToCartButton);
        return this;
    }

    public ProductDetailsPage removeFromCart() {
        click(removeButton);
        return this;
    }

    public ProductsPage backToProducts() {
        click(backToProductsButton);
        wait.waitForUrlContains("inventory.html");
        return new ProductsPage(driver);
    }
}
