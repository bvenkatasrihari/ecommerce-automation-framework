package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing Checkout Step Two (order summary and totals verification).
 */
public class CheckoutOverviewPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By cartItemNames = By.cssSelector(".cart_item .inventory_item_name");
    private final By cartItemPrices = By.cssSelector(".cart_item .inventory_item_price");
    private final By itemTotalLabel = By.cssSelector("[data-test='subtotal-label']");
    private final By taxLabel = By.cssSelector("[data-test='tax-label']");
    private final By totalLabel = By.cssSelector("[data-test='total-label']");
    private final By finishButton = By.id("finish");
    private final By cancelButton = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(pageTitle) && getCurrentUrl().contains("checkout-step-two.html");
    }

    public List<String> getItemNames() {
        List<WebElement> elements = findVisibleElements(cartItemNames);
        List<String> names = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public List<Double> getItemPrices() {
        List<WebElement> elements = findVisibleElements(cartItemPrices);
        List<Double> prices = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            prices.add(parsePrice(element.getText()));
        }
        return prices;
    }

    public double getItemTotal() {
        return parsePrice(getText(itemTotalLabel));
    }

    public double getTax() {
        return parsePrice(getText(taxLabel));
    }

    public double getTotal() {
        return parsePrice(getText(totalLabel));
    }

    public CheckoutCompletePage clickFinish() {
        click(finishButton);
        wait.waitForUrlContains("checkout-complete.html");
        return new CheckoutCompletePage(driver);
    }

    public ProductsPage clickCancel() {
        click(cancelButton);
        return new ProductsPage(driver);
    }
}
