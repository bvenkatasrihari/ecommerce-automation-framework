package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.CartPage;
import com.automation.pages.CheckoutCompletePage;
import com.automation.pages.CheckoutInfoPage;
import com.automation.pages.CheckoutOverviewPage;
import com.automation.utils.ConfigReader;
import com.automation.utils.JsonReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;

/**
 * Test suite for checkout workflow, form validation, cancellation, and price calculations.
 */
public class CheckoutTests extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @DataProvider(name = "checkoutJsonData")
    public Object[][] provideCheckoutJsonData() {
        return JsonReader.getJsonData("testdata/checkout-data.json");
    }

    @Test(
            testName = "TC_CHK_001",
            priority = 1,
            groups = {"smoke", "regression"},
            dataProvider = "checkoutJsonData",
            description = "[TC_CHK_001] Verify data-driven checkout via JSON completes order successfully"
    )
    public void testCheckoutWithValidData(Map<String, String> checkoutData) {
        CheckoutCompletePage completePage = loginAsStandardUser()
                .addProductToCart(checkoutData.get("product"))
                .openCart()
                .proceedToCheckout()
                .submitCustomerInfo(
                        checkoutData.get("firstName"),
                        checkoutData.get("lastName"),
                        checkoutData.get("postalCode")
                )
                .clickFinish();

        Assert.assertTrue(completePage.isDisplayed(), "Expected Checkout Complete page to be displayed.");
        Assert.assertEquals(
                completePage.getConfirmationHeader(),
                "Thank you for your order!",
                "Unexpected order confirmation header."
        );
    }

    @Test(
            testName = "TC_CHK_002",
            priority = 2,
            groups = {"regression"},
            description = "[TC_CHK_002] Verify error message when first name is missing during checkout"
    )
    public void testCheckoutMissingFirstName() {
        CheckoutInfoPage infoPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .openCart()
                .proceedToCheckout()
                .enterCustomerInfo(
                        "",
                        ConfigReader.get("checkoutLastName"),
                        ConfigReader.get("checkoutPostalCode")
                )
                .clickContinueExpectingError();

        Assert.assertTrue(infoPage.isErrorDisplayed(), "Expected error banner for missing first name.");
        Assert.assertTrue(
                infoPage.getErrorMessage().contains("First Name is required"),
                "Unexpected error message: " + infoPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_CHK_003",
            priority = 3,
            groups = {"regression"},
            description = "[TC_CHK_003] Verify error message when last name is missing during checkout"
    )
    public void testCheckoutMissingLastName() {
        CheckoutInfoPage infoPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .openCart()
                .proceedToCheckout()
                .enterCustomerInfo(
                        ConfigReader.get("checkoutFirstName"),
                        "",
                        ConfigReader.get("checkoutPostalCode")
                )
                .clickContinueExpectingError();

        Assert.assertTrue(infoPage.isErrorDisplayed(), "Expected error banner for missing last name.");
        Assert.assertTrue(
                infoPage.getErrorMessage().contains("Last Name is required"),
                "Unexpected error message: " + infoPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_CHK_004",
            priority = 4,
            groups = {"regression"},
            description = "[TC_CHK_004] Verify error message when postal code is missing during checkout"
    )
    public void testCheckoutMissingPostalCode() {
        CheckoutInfoPage infoPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .openCart()
                .proceedToCheckout()
                .enterCustomerInfo(
                        ConfigReader.get("checkoutFirstName"),
                        ConfigReader.get("checkoutLastName"),
                        ""
                )
                .clickContinueExpectingError();

        Assert.assertTrue(infoPage.isErrorDisplayed(), "Expected error banner for missing postal code.");
        Assert.assertTrue(
                infoPage.getErrorMessage().contains("Postal Code is required"),
                "Unexpected error message: " + infoPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_CHK_005",
            priority = 5,
            groups = {"regression"},
            description = "[TC_CHK_005] Verify cancelling checkout info returns user to Cart page"
    )
    public void testCancelCheckoutReturnsToCart() {
        CartPage cartPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .openCart()
                .proceedToCheckout()
                .cancelCheckout();

        Assert.assertTrue(cartPage.isDisplayed(), "Expected cancelling checkout to return to Cart page.");
    }

    @Test(
            testName = "TC_CHK_006",
            priority = 6,
            groups = {"regression"},
            description = "[TC_CHK_006] Verify item total, 8% tax, and grand total math on Checkout Overview"
    )
    public void testCheckoutOverviewTotalsCalculation() {
        CheckoutOverviewPage overviewPage = loginAsStandardUser()
                .addProductToCart(BACKPACK)
                .addProductToCart(BIKE_LIGHT)
                .openCart()
                .proceedToCheckout()
                .submitCustomerInfo(
                        ConfigReader.get("checkoutFirstName"),
                        ConfigReader.get("checkoutLastName"),
                        ConfigReader.get("checkoutPostalCode")
                );

        List<Double> itemPrices = overviewPage.getItemPrices();
        double expectedItemTotal = itemPrices.stream().mapToDouble(Double::doubleValue).sum();
        double actualItemTotal = overviewPage.getItemTotal();
        double actualTax = overviewPage.getTax();
        double actualTotal = overviewPage.getTotal();

        double expectedTax = Math.round(expectedItemTotal * 0.08 * 100.0) / 100.0;
        double expectedGrandTotal = Math.round((actualItemTotal + actualTax) * 100.0) / 100.0;

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualItemTotal, expectedItemTotal, 0.01, "Item total mismatch.");
        softAssert.assertEquals(actualTax, expectedTax, 0.01, "Tax calculation (8%) mismatch.");
        softAssert.assertEquals(actualTotal, expectedGrandTotal, 0.01, "Grand total (item total + tax) mismatch.");
        softAssert.assertAll();
    }
}
