package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing the SauceDemo inventory/products catalog page.
 */
public class ProductsPage extends BasePage {

    private final By pageTitle = By.cssSelector("[data-test='title']");
    private final By inventoryItems = By.cssSelector(".inventory_item");
    private final By inventoryItemNames = By.cssSelector(".inventory_item_name");
    private final By inventoryItemPrices = By.cssSelector(".inventory_item_price");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return wait.waitForUrlContains("inventory.html")
                && wait.waitForTextPresent(pageTitle, "Products")
                && isDisplayed(pageTitle);
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        return findVisibleElements(inventoryItems).size();
    }

    public ProductsPage sortBy(String visibleText) {
        log.info("Sorting products by '{}'", visibleText);
        selectByVisibleText(sortDropdown, visibleText);
        return this;
    }

    public List<String> getProductNames() {
        List<WebElement> elements = findVisibleElements(inventoryItemNames);
        List<String> names = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public List<Double> getProductPrices() {
        List<WebElement> elements = findVisibleElements(inventoryItemPrices);
        List<Double> prices = new ArrayList<>(elements.size());
        for (WebElement element : elements) {
            prices.add(parsePrice(element.getText()));
        }
        return prices;
    }

    public ProductsPage addProductToCart(String productName) {
        log.info("Adding product '{}' to cart", productName);
        click(productActionButton(productName));
        return this;
    }

    public ProductsPage removeProductFromCart(String productName) {
        log.info("Removing product '{}' from cart on Products page", productName);
        click(productActionButton(productName));
        return this;
    }

    public String getProductButtonText(String productName) {
        return getText(productActionButton(productName));
    }

    public ProductDetailsPage openProductDetails(String productName) {
        log.info("Opening details for product '{}'", productName);
        By nameLink = By.xpath("//div[contains(@class,'inventory_item_name') and normalize-space()='"
                + productName + "']");
        click(nameLink);
        wait.waitForUrlContains("inventory-item.html");
        return new ProductDetailsPage(driver);
    }

    private By productActionButton(String productName) {
        return By.xpath("//div[@class='inventory_item'][.//div[contains(@class,'inventory_item_name') "
                + "and normalize-space()='" + productName + "']]//button");
    }
}
