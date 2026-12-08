package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.ProductDetailsPage;
import com.automation.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Test suite for product catalog listing, sorting, product details, and cart badge updates.
 */
public class ProductsTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";

    @Test(
            testName = "TC_PROD_001",
            priority = 1,
            groups = {"smoke", "regression"},
            description = "[TC_PROD_001] Verify Products catalog displays all 6 items"
    )
    public void testProductListDisplaysSixItems() {
        ProductsPage productsPage = loginAsStandardUser();

        Assert.assertEquals(
                productsPage.getProductCount(),
                6,
                "Expected exactly 6 products on the Products page."
        );
    }

    @Test(
            testName = "TC_PROD_002",
            priority = 2,
            groups = {"regression"},
            description = "[TC_PROD_002] Verify products sort alphabetically A to Z"
    )
    public void testSortProductsNameAToZ() {
        ProductsPage productsPage = loginAsStandardUser()
                .sortBy("Name (A to Z)");

        List<String> actualNames = productsPage.getProductNames();
        List<String> expectedNames = new ArrayList<>(actualNames);
        Collections.sort(expectedNames);

        Assert.assertEquals(actualNames, expectedNames, "Products are not sorted alphabetically A to Z.");
    }

    @Test(
            testName = "TC_PROD_003",
            priority = 3,
            groups = {"regression"},
            description = "[TC_PROD_003] Verify products sort alphabetically Z to A"
    )
    public void testSortProductsNameZToA() {
        ProductsPage productsPage = loginAsStandardUser()
                .sortBy("Name (Z to A)");

        List<String> actualNames = productsPage.getProductNames();
        List<String> expectedNames = new ArrayList<>(actualNames);
        expectedNames.sort(Collections.reverseOrder());

        Assert.assertEquals(actualNames, expectedNames, "Products are not sorted alphabetically Z to A.");
    }

    @Test(
            testName = "TC_PROD_004",
            priority = 4,
            groups = {"regression"},
            description = "[TC_PROD_004] Verify products sort by price low to high"
    )
    public void testSortProductsPriceLowToHigh() {
        ProductsPage productsPage = loginAsStandardUser()
                .sortBy("Price (low to high)");

        List<Double> actualPrices = productsPage.getProductPrices();
        List<Double> expectedPrices = new ArrayList<>(actualPrices);
        Collections.sort(expectedPrices);

        Assert.assertEquals(actualPrices, expectedPrices, "Products are not sorted by price low to high.");
    }

    @Test(
            testName = "TC_PROD_005",
            priority = 5,
            groups = {"regression"},
            description = "[TC_PROD_005] Verify products sort by price high to low"
    )
    public void testSortProductsPriceHighToLow() {
        ProductsPage productsPage = loginAsStandardUser()
                .sortBy("Price (high to low)");

        List<Double> actualPrices = productsPage.getProductPrices();
        List<Double> expectedPrices = new ArrayList<>(actualPrices);
        expectedPrices.sort(Comparator.reverseOrder());

        Assert.assertEquals(actualPrices, expectedPrices, "Products are not sorted by price high to low.");
    }

    @Test(
            testName = "TC_PROD_006",
            priority = 6,
            groups = {"regression"},
            description = "[TC_PROD_006] Verify opening product details shows correct name, price, and description"
    )
    public void testProductDetailsDisplay() {
        ProductDetailsPage detailsPage = loginAsStandardUser()
                .openProductDetails(BACKPACK);

        Assert.assertTrue(detailsPage.isDisplayed(), "Expected Product Details page to be displayed.");
        Assert.assertEquals(detailsPage.getProductName(), BACKPACK, "Product name mismatch on details page.");
        Assert.assertEquals(detailsPage.getProductPrice(), 29.99, 0.001, "Product price mismatch on details page.");
        Assert.assertFalse(
                detailsPage.getProductDescription().isEmpty(),
                "Expected non-empty product description on details page."
        );
    }

    @Test(
            testName = "TC_PROD_007",
            priority = 7,
            groups = {"smoke", "regression"},
            description = "[TC_PROD_007] Verify adding a product updates the cart badge count"
    )
    public void testAddToCartUpdatesBadge() {
        ProductsPage productsPage = loginAsStandardUser();
        Assert.assertEquals(productsPage.getCartBadgeCount(), 0, "Expected empty cart badge initially.");

        productsPage.addProductToCart(BACKPACK);

        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Expected cart badge to show 1 after adding item.");
        Assert.assertEquals(
                productsPage.getProductButtonText(BACKPACK),
                "Remove",
                "Expected button text to change to 'Remove' after adding item."
        );
    }

    @Test(
            testName = "TC_PROD_008",
            priority = 8,
            groups = {"regression"},
            description = "[TC_PROD_008] Verify removing a product on Products page clears the cart badge"
    )
    public void testRemoveFromCartUpdatesBadgeBack() {
        ProductsPage productsPage = loginAsStandardUser()
                .addProductToCart(BACKPACK);
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1, "Expected cart badge to show 1 before removal.");

        productsPage.removeProductFromCart(BACKPACK);

        Assert.assertEquals(productsPage.getCartBadgeCount(), 0, "Expected cart badge to clear after removal.");
        Assert.assertEquals(
                productsPage.getProductButtonText(BACKPACK),
                "Add to cart",
                "Expected button text to revert to 'Add to cart' after removal."
        );
    }
}
