package com.automation.base;

import com.automation.pages.CartPage;
import com.automation.pages.LoginPage;
import com.automation.utils.LoggerUtil;
import com.automation.utils.WaitUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.function.Supplier;

/**
 * Base class for all Page Objects. Provides explicit-wait UI interaction wrappers
 * and shared header/navigation actions across SauceDemo pages.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final Logger log = LoggerUtil.getLogger(getClass());

    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By shoppingCartLink = By.cssSelector("[data-test='shopping-cart-link']");
    private final By shoppingCartBadge = By.cssSelector("[data-test='shopping-cart-badge']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    protected void click(By locator) {
        retryOnStale(() -> {
            wait.waitForClickable(locator).click();
            return null;
        });
    }

    protected void type(By locator, String text) {
        retryOnStale(() -> {
            WebElement element = wait.waitForVisibility(locator);
            element.clear();
            if (text != null && !text.isEmpty()) {
                element.sendKeys(text);
            }
            return null;
        });
    }

    protected String getText(By locator) {
        return retryOnStale(() -> wait.waitForVisibility(locator).getText().trim());
    }

    protected boolean isDisplayed(By locator) {
        try {
            return retryOnStale(() -> wait.waitForVisibility(locator).isDisplayed());
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        retryOnStale(() -> {
            WebElement dropdown = wait.waitForVisibility(locator);
            new Select(dropdown).selectByVisibleText(visibleText);
            return null;
        });
    }

    protected List<WebElement> findVisibleElements(By locator) {
        return wait.waitForAllVisible(locator);
    }

    private <T> T retryOnStale(Supplier<T> action) {
        int attempts = 0;
        while (true) {
            try {
                return action.get();
            } catch (StaleElementReferenceException e) {
                if (++attempts >= 3) {
                    throw e;
                }
                log.debug("Retrying UI operation after StaleElementReferenceException (attempt {})", attempts);
            }
        }
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Parses a SauceDemo currency label (e.g. {@code "$29.99"} or {@code "Item total: $39.98"}) into a double.
     */
    protected double parsePrice(String priceText) {
        int dollarIdx = priceText.indexOf('$');
        String numeric = dollarIdx >= 0 ? priceText.substring(dollarIdx + 1) : priceText;
        return Double.parseDouble(numeric.trim());
    }

    /**
     * Returns the item count shown on the header shopping cart badge, or 0 if no badge is present.
     */
    public int getCartBadgeCount() {
        wait.waitForVisibility(shoppingCartLink);
        List<WebElement> badges = driver.findElements(shoppingCartBadge);
        if (badges.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }

    public CartPage openCart() {
        click(shoppingCartLink);
        wait.waitForUrlContains("cart.html");
        return new CartPage(driver);
    }

    public LoginPage logout() {
        wait.waitForVisibility(menuButton);
        click(menuButton);
        try {
            wait.waitForClickable(logoutLink).click();
        } catch (TimeoutException e) {
            log.warn("Sidebar menu did not open on first click; retrying menu toggle");
            click(menuButton);
            wait.waitForClickable(logoutLink).click();
        }
        wait.waitForVisibility(By.id("login-button"));
        return new LoginPage(driver);
    }
}
