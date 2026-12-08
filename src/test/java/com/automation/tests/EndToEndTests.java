package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.CartPage;
import com.automation.pages.CheckoutCompletePage;
import com.automation.pages.LoginPage;
import com.automation.pages.ProductsPage;
import com.automation.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * End-to-end user journey tests spanning login, catalog browsing, cart, checkout, and logout.
 */
public class EndToEndTests extends BaseTest {

    @Test(
            testName = "TC_E2E_001",
            priority = 1,
            groups = {"smoke", "e2e"},
            description = "[TC_E2E_001] Full purchase journey: login, sort, add 2 items, checkout, confirm, back to products, logout"
    )
    public void testCompletePurchaseAndLogoutFlow() {
        ProductsPage productsPage = loginAsStandardUser()
                .sortBy("Price (low to high)");

        List<String> sortedNames = productsPage.getProductNames();
        String firstItem = sortedNames.get(0);
        String secondItem = sortedNames.get(1);

        CheckoutCompletePage completePage = productsPage
                .addProductToCart(firstItem)
                .addProductToCart(secondItem)
                .openCart()
                .proceedToCheckout()
                .submitCustomerInfo(
                        ConfigReader.get("checkoutFirstName"),
                        ConfigReader.get("checkoutLastName"),
                        ConfigReader.get("checkoutPostalCode")
                )
                .clickFinish();

        Assert.assertTrue(completePage.isDisplayed(), "Expected Checkout Complete page to be displayed.");
        Assert.assertEquals(
                completePage.getConfirmationHeader(),
                "Thank you for your order!",
                "Order confirmation header mismatch."
        );

        ProductsPage returnedProductsPage = completePage.backToProducts();
        Assert.assertTrue(returnedProductsPage.isDisplayed(), "Expected Back Home to return to Products page.");
        Assert.assertEquals(returnedProductsPage.getCartBadgeCount(), 0, "Expected cart to be empty after checkout.");

        LoginPage loginPage = returnedProductsPage.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Expected Login page after logout.");
    }

    @Test(
            testName = "TC_E2E_002",
            priority = 2,
            groups = {"e2e", "regression"},
            description = "[TC_E2E_002] End-to-end purchase starting from Product Details page"
    )
    public void testPurchaseFromProductDetailsFlow() {
        String targetProduct = "Sauce Labs Fleece Jacket";

        CartPage cartPage = loginAsStandardUser()
                .openProductDetails(targetProduct)
                .addToCart()
                .openCart();

        Assert.assertTrue(cartPage.getCartItemNames().contains(targetProduct),
                "Expected selected item in cart from Product Details page.");

        CheckoutCompletePage completePage = cartPage
                .proceedToCheckout()
                .submitCustomerInfo(
                        ConfigReader.get("checkoutFirstName"),
                        ConfigReader.get("checkoutLastName"),
                        ConfigReader.get("checkoutPostalCode")
                )
                .clickFinish();

        Assert.assertEquals(
                completePage.getConfirmationHeader(),
                "Thank you for your order!",
                "Expected confirmation message after completing checkout."
        );

        LoginPage loginPage = completePage.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Expected Login page after logout.");
    }
}
