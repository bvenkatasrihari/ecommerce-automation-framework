package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.CartPage;
import com.automation.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Test suite for shopping cart operations and navigation persistence.
 */
public class CartTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @Test(
            testName = "TC_CART_001",
            priority = 1,
            groups = {"smoke", "regression"},
            description = "[TC_CART_001] Verify adding multiple items reflects accurately on Cart page"
    )
    public void testAddMultipleItemsAndVerifyCart() {
        CartPage cartPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .addProductToCart(BIKE_LIGHT)
                .openCart();

        Assert.assertTrue(cartPage.isDisplayed(), "Expected Cart page to be displayed.");
        Assert.assertEquals(cartPage.getCartItemCount(), 2, "Expected 2 items in cart.");
        List<String> items = cartPage.getCartItemNames();
        Assert.assertTrue(items.contains(BACKPACK), "Cart should contain " + BACKPACK);
        Assert.assertTrue(items.contains(BIKE_LIGHT), "Cart should contain " + BIKE_LIGHT);
    }

    @Test(
            testName = "TC_CART_002",
            priority = 2,
            groups = {"regression"},
            description = "[TC_CART_002] Verify removing an item from Cart page updates item count and badge"
    )
    public void testRemoveItemFromCartPage() {
        CartPage cartPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .addProductToCart(BIKE_LIGHT)
                .openCart()
                .removeItem(BACKPACK);

        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Expected 1 item remaining after removal.");
        Assert.assertEquals(cartPage.getCartBadgeCount(), 1, "Expected cart badge to decrement to 1.");
        Assert.assertFalse(
                cartPage.getCartItemNames().contains(BACKPACK),
                "Removed item should no longer appear in cart."
        );
    }

    @Test(
            testName = "TC_CART_003",
            priority = 3,
            groups = {"regression"},
            description = "[TC_CART_003] Verify Continue Shopping button navigates back to Products page"
    )
    public void testContinueShoppingNavigation() {
        ProductsPage productsPage = loginAsStandardUser()
                .openCart()
                .continueShopping();

        Assert.assertTrue(
                productsPage.isDisplayed(),
                "Expected Continue Shopping button to return to Products page."
        );
    }

    @Test(
            testName = "TC_CART_004",
            priority = 4,
            groups = {"regression"},
            description = "[TC_CART_004] Verify cart items persist when navigating across pages"
    )
    public void testCartPersistsAcrossPageNavigation() {
        CartPage cartPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .openProductDetails(BIKE_LIGHT)
                .backToProducts()
                .openCart();

        Assert.assertEquals(cartPage.getCartBadgeCount(), 1, "Cart badge should persist across navigation.");
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart item count should persist across navigation.");
        Assert.assertTrue(
                cartPage.getCartItemNames().contains(BACKPACK),
                "Added item should remain in cart after navigating between pages."
        );
    }
}
