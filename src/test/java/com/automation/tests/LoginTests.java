package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.LoginPage;
import com.automation.pages.ProductsPage;
import com.automation.utils.ConfigReader;
import com.automation.utils.ExcelReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Authentication test suite covering valid login, locked account,
 * invalid/empty field validation, and logout flows.
 */
public class LoginTests extends BaseTest {

    @Test(
            testName = "TC_LOGIN_001",
            priority = 1,
            groups = {"smoke", "regression"},
            description = "[TC_LOGIN_001] Verify valid login with standard_user navigates to Products page"
    )
    public void testValidStandardUserLogin() {
        ProductsPage productsPage = loginAsStandardUser();

        Assert.assertTrue(
                productsPage.isDisplayed(),
                "Expected Products page to be displayed after valid standard_user login."
        );
    }

    @Test(
            testName = "TC_LOGIN_002",
            priority = 2,
            groups = {"regression"},
            description = "[TC_LOGIN_002] Verify locked_out_user sees account locked error message"
    )
    public void testLockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError(
                ConfigReader.get("lockedUsername"),
                ConfigReader.get("defaultPassword")
        );

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error banner for locked_out_user.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Sorry, this user has been locked out."),
                "Unexpected locked user error message: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_003",
            priority = 3,
            groups = {"regression"},
            description = "[TC_LOGIN_003] Verify error message for invalid username with valid password"
    )
    public void testInvalidUsernameLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError(
                ConfigReader.get("invalidUsername"),
                ConfigReader.get("defaultPassword")
        );

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error banner for invalid username.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username and password do not match"),
                "Unexpected error message: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_004",
            priority = 4,
            groups = {"regression"},
            description = "[TC_LOGIN_004] Verify error message for valid username with invalid password"
    )
    public void testInvalidPasswordLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError(
                ConfigReader.get("standardUsername"),
                ConfigReader.get("invalidPassword")
        );

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error banner for invalid password.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username and password do not match"),
                "Unexpected error message: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_005",
            priority = 5,
            groups = {"regression"},
            description = "[TC_LOGIN_005] Verify validation error when username is empty"
    )
    public void testEmptyUsernameLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError(
                "",
                ConfigReader.get("defaultPassword")
        );

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected validation error when username is empty.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username is required"),
                "Unexpected empty username error: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_006",
            priority = 6,
            groups = {"regression"},
            description = "[TC_LOGIN_006] Verify validation error when password is empty"
    )
    public void testEmptyPasswordLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError(
                ConfigReader.get("standardUsername"),
                ""
        );

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected validation error when password is empty.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Password is required"),
                "Unexpected empty password error: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_007",
            priority = 7,
            groups = {"regression"},
            description = "[TC_LOGIN_007] Verify validation error when both username and password are empty"
    )
    public void testEmptyCredentialsLogin() {
        LoginPage loginPage = new LoginPage(getDriver()).loginExpectingError("", "");

        Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected validation error when both fields are empty.");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username is required"),
                "Unexpected empty credentials error: " + loginPage.getErrorMessage()
        );
    }

    @Test(
            testName = "TC_LOGIN_008",
            priority = 8,
            groups = {"smoke", "regression"},
            description = "[TC_LOGIN_008] Verify logging out from Products page returns to Login page"
    )
    public void testLogoutReturnsToLoginPage() {
        LoginPage loginPage = loginAsStandardUser().logout();

        Assert.assertTrue(
                loginPage.isLoginPageDisplayed(),
                "Expected Login page to be displayed after logging out."
        );
    }

    @DataProvider(name = "excelLoginData")
    public Object[][] provideExcelLoginData() {
        return ExcelReader.getSheetData("testdata/login-data.xlsx", "LoginData");
    }

    @Test(
            testName = "TC_LOGIN_009",
            priority = 9,
            groups = {"regression"},
            dataProvider = "excelLoginData",
            description = "[TC_LOGIN_009] Data-driven login verification using Excel test data"
    )
    public void testDataDrivenLogin(String username, String password, String expectedResult, String expectedMessage) {
        LoginPage loginPage = new LoginPage(getDriver());
        if ("SUCCESS".equalsIgnoreCase(expectedResult)) {
            ProductsPage productsPage = loginPage.loginAs(username, password);
            Assert.assertTrue(
                    productsPage.isDisplayed(),
                    "Expected Products page for valid user: " + username
            );
        } else {
            loginPage.loginExpectingError(username, password);
            Assert.assertTrue(loginPage.isErrorDisplayed(), "Expected error banner for user: " + username);
            Assert.assertTrue(
                    loginPage.getErrorMessage().contains(expectedMessage),
                    "Expected error containing '" + expectedMessage + "' but got: " + loginPage.getErrorMessage()
            );
        }
    }

    @Test(
            enabled = false,
            testName = "TC_DEMO_FAIL_001",
            priority = 99,
            groups = {"demo"},
            description = "[TC_DEMO_FAIL_001] Intentionally failing test (disabled by default) to demonstrate failure screenshots and retry analyzer"
    )
    public void testIntentionalFailureForDemo() {
        ProductsPage productsPage = loginAsStandardUser();
        Assert.assertEquals(
                productsPage.getPageTitle(),
                "Non-Existent Title",
                "Intentional failure to demonstrate screenshot capture and RetryAnalyzer."
        );
    }
}
