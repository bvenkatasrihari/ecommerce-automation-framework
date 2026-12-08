package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing Checkout Complete (order confirmation screen).
 */
public class CheckoutCompletePage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By completeHeader = By.cssSelector("[data-test='complete-header']");
    private final By completeMessage = By.cssSelector("[data-test='complete-text']");
    private final By backHomeButton = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(pageTitle) && getCurrentUrl().contains("checkout-complete.html");
    }

    public String getConfirmationHeader() {
        return getText(completeHeader);
    }

    public String getConfirmationMessage() {
        return getText(completeMessage);
    }

    public ProductsPage backToProducts() {
        click(backHomeButton);
        return new ProductsPage(driver);
    }
}
