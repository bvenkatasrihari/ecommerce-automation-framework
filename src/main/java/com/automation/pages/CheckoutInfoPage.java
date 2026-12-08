package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object representing Checkout Step One (customer information form).
 */
public class CheckoutInfoPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(pageTitle) && getCurrentUrl().contains("checkout-step-one.html");
    }

    public CheckoutInfoPage enterFirstName(String firstName) {
        type(firstNameInput, firstName);
        return this;
    }

    public CheckoutInfoPage enterLastName(String lastName) {
        type(lastNameInput, lastName);
        return this;
    }

    public CheckoutInfoPage enterPostalCode(String postalCode) {
        type(postalCodeInput, postalCode);
        return this;
    }

    public CheckoutInfoPage enterCustomerInfo(String firstName, String lastName, String postalCode) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        return this;
    }

    public CheckoutOverviewPage clickContinue() {
        click(continueButton);
        wait.waitForUrlContains("checkout-step-two.html");
        return new CheckoutOverviewPage(driver);
    }

    public CheckoutInfoPage clickContinueExpectingError() {
        click(continueButton);
        return this;
    }

    public CheckoutOverviewPage submitCustomerInfo(String firstName, String lastName, String postalCode) {
        enterCustomerInfo(firstName, lastName, postalCode);
        return clickContinue();
    }

    public CartPage cancelCheckout() {
        click(cancelButton);
        return new CartPage(driver);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
