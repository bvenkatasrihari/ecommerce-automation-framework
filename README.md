# E-Commerce UI Test Automation Framework

[![CI Build Status](https://github.com/bvenkatasrihari/ecommerce-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/bvenkatasrihari/ecommerce-automation-framework/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-25-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.27.0-green)
![TestNG](https://img.shields.io/badge/TestNG-7.10.2-blue)
![Maven](https://img.shields.io/badge/Maven-3.9+-blueviolet)

A production-quality, interview-ready Selenium WebDriver 4 + TestNG UI automation framework built in Java 25 against [SauceDemo](https://www.saucedemo.com). It demonstrates Page Object Model (POM), thread-safe parallel execution, Excel & JSON data-driven testing, Extent Reports 5 HTML reporting with failure screenshots, automatic retry logic, Log4j2 logging, and GitHub Actions CI.

---

## Tech Stack

| Component | Technology | Version | Purpose |
| --- | --- | --- | --- |
| Language | Java | 25 (LTS) | Core implementation |
| Build Tool | Maven | 3.9+ | Dependency & test lifecycle management |
| Browser Automation | Selenium WebDriver (Selenium Manager) | 4.27.0 | Cross-browser UI automation (Chrome, Firefox, Edge) |
| Test Runner | TestNG | 7.10.2 | Test orchestration, groups, `@DataProvider`, parallel runs |
| HTML Reporting | Extent Reports | 5.1.2 | Interactive HTML reports with Base64 failure screenshots |
| Logging | Log4j2 | 2.24.3 | Structured console and rolling file logging |
| Excel Data | Apache POI | 5.3.0 | Data-driven tests from `.xlsx` workbooks |
| JSON Data | Jackson Databind | 2.18.2 | Data-driven tests from `.json` arrays |
| CI/CD | GitHub Actions | `ubuntu-latest` | Automated headless Chrome runs on push, PR, and nightly cron |

---

## Framework Architecture & Folder Structure

The framework separates browser lifecycle, explicit wait primitives, page abstractions, test data readers, listeners, and test suites into cleanly decoupled layers:

```text
ecommerce-automation/
├── pom.xml
├── testng.xml                  (Full suite, parallel classes, thread-count=3)
├── testng-smoke.xml            (Smoke subset filtering group="smoke")
├── README.md
├── .gitignore
├── .github/workflows/ci.yml
├── src/
│   ├── main/java/com/automation/
│   │   ├── base/
│   │   │   ├── BaseTest.java           (@BeforeMethod/@AfterMethod lifecycle)
│   │   │   ├── DriverFactory.java      (ThreadLocal<WebDriver>, Chrome/Firefox/Edge)
│   │   │   └── BasePage.java           (Explicit-wait UI wrappers & shared header)
│   │   ├── pages/
│   │   │   ├── LoginPage.java
│   │   │   ├── ProductsPage.java
│   │   │   ├── ProductDetailsPage.java
│   │   │   ├── CartPage.java
│   │   │   ├── CheckoutInfoPage.java
│   │   │   ├── CheckoutOverviewPage.java
│   │   │   └── CheckoutCompletePage.java
│   │   ├── utils/
│   │   │   ├── WaitUtils.java          (WebDriverWait wrappers; no Thread.sleep)
│   │   │   ├── ConfigReader.java       (config.properties + -D system overrides)
│   │   │   ├── ExcelReader.java        (Apache POI reader)
│   │   │   ├── JsonReader.java         (Jackson JSON reader)
│   │   │   ├── ScreenshotUtil.java     (PNG + Base64 failure capture)
│   │   │   ├── ExtentManager.java      (ThreadLocal<ExtentTest> report manager)
│   │   │   └── LoggerUtil.java         (Log4j2 factory)
│   │   └── listeners/
│   │       ├── TestListener.java       (ITestListener + ISuiteListener)
│   │       ├── RetryAnalyzer.java      (Configurable retry count)
│   │       └── RetryTransformer.java   (Global IAnnotationTransformer)
│   └── test/
│       ├── java/com/automation/tests/
│       │   ├── LoginTests.java
│       │   ├── ProductsTests.java
│       │   ├── CartTests.java
│       │   ├── CheckoutTests.java
│       │   └── EndToEndTests.java
│       └── resources/
│           ├── config.properties
│           ├── log4j2.xml
│           └── testdata/
│               ├── login-data.xlsx
│               └── checkout-data.json
├── reports/        (generated, gitignored)
├── screenshots/    (generated, gitignored)
└── logs/           (generated, gitignored)
```

---

## Prerequisites & Setup

1. **JDK 25 (LTS)** installed and `JAVA_HOME` configured.
2. **Apache Maven 3.9+** installed and available on `PATH`.
3. **Browser** installed locally (`Chrome`, `Firefox`, or `Edge`). Selenium Manager (built into Selenium 4) automatically downloads and caches the matching driver binary.
4. Clone the repository and enter the project directory:

```bash
git clone <your-repo-url>
cd ecommerce-automation
```

---

## Running Tests

### Run Full Suite (Parallel, Default Config)
```bash
mvn clean test
```

### Run Full Suite in Headless Chrome
```bash
mvn clean test -Dheadless=true -Dbrowser=chrome
```

### Run Smoke Suite Only
```bash
# Bash / Zsh / Linux / macOS
mvn clean test -Dheadless=true -DsuiteXmlFile=testng-smoke.xml

# Windows PowerShell (quote -D properties containing dots)
mvn clean test -Dheadless=true "-DsuiteXmlFile=testng-smoke.xml"
```

### Run on a Specific Browser
```bash
mvn clean test -Dbrowser=firefox -Dheadless=true
mvn clean test -Dbrowser=edge -Dheadless=true
```

### Override Retry Count or Timeout
```bash
mvn clean test -Dheadless=true -DretryCount=2 -Dtimeout=15
```

### Parallel Execution
`testng.xml` and `testng-smoke.xml` are pre-configured with `parallel="classes" thread-count="3"`. Each thread receives an isolated `WebDriver` instance via `ThreadLocal<WebDriver>` in `DriverFactory` and an isolated `ExtentTest` node via `ThreadLocal<ExtentTest>` in `ExtentManager`.

---

## Reports, Screenshots, and Logs

| Artifact | Location | Notes |
| --- | --- | --- |
| **Extent HTML Report** | `reports/TestReport_<timestamp>.html` | Created per suite run; contains test statuses, group tags, system info, and embedded Base64 screenshots on failure. |
| **Failure Screenshots** | `screenshots/<methodName>_<timestamp>.png` | Automatically captured in `TestListener.onTestFailure` before `@AfterMethod` quits the browser. |
| **Execution Logs** | `logs/automation.log` | Written simultaneously to console and rolling file (`10MB` max size, up to 5 archives) via `log4j2.xml`. |

### Report Preview

**Extent Report — Dashboard Overview**

![Extent Report Dashboard](docs/images/extent-report-dashboard.png)

**Extent Report — Test Execution Details**

![Extent Report Test Details](docs/images/extent-report-tests.png)

---

## Demonstrating Failure Screenshots & Retry Analyzer

`LoginTests.testIntentionalFailureForDemo` (`TC_DEMO_FAIL_001`) is included with `enabled = false` so normal CI runs remain green while allowing interviewers or candidates to demonstrate failure reporting and retries on demand:

1. Temporarily set `enabled = true` on `testIntentionalFailureForDemo` in `src/test/java/com/automation/tests/LoginTests.java`.
2. Run:
   ```bash
   mvn test -Dheadless=true "-Dgroups=demo"
   ```
3. Observe:
   - `RetryAnalyzer` retries the failed test up to `retryCount` times (logging `TEST SKIP` for retried attempts).
   - `ScreenshotUtil` saves a `.png` file under `screenshots/`.
   - `ExtentManager` embeds the failure screenshot and stack trace in `reports/TestReport_<timestamp>.html`.
4. Restore `enabled = false` before committing.

---

## Test Cases Covered

| ID | Class | Test Method | Priority | Groups | Description |
| --- | --- | --- | --- | --- | --- |
| `TC_LOGIN_001` | `LoginTests` | `testValidStandardUserLogin` | 1 | `smoke`, `regression` | Valid `standard_user` login navigates to Products page |
| `TC_LOGIN_002` | `LoginTests` | `testLockedOutUserLogin` | 2 | `regression` | `locked_out_user` displays account locked error |
| `TC_LOGIN_003` | `LoginTests` | `testInvalidUsernameLogin` | 3 | `regression` | Invalid username displays credential mismatch error |
| `TC_LOGIN_004` | `LoginTests` | `testInvalidPasswordLogin` | 4 | `regression` | Invalid password displays credential mismatch error |
| `TC_LOGIN_005` | `LoginTests` | `testEmptyUsernameLogin` | 5 | `regression` | Empty username displays required field error |
| `TC_LOGIN_006` | `LoginTests` | `testEmptyPasswordLogin` | 6 | `regression` | Empty password displays required field error |
| `TC_LOGIN_007` | `LoginTests` | `testEmptyCredentialsLogin` | 7 | `regression` | Both fields empty displays username required error |
| `TC_LOGIN_008` | `LoginTests` | `testLogoutReturnsToLoginPage` | 8 | `smoke`, `regression` | Logout from sidebar returns user to Login page |
| `TC_LOGIN_009` | `LoginTests` | `testDataDrivenLogin` | 9 | `regression` | Excel-driven login across 6 valid/invalid/locked/glitch accounts |
| `TC_DEMO_FAIL_001` | `LoginTests` | `testIntentionalFailureForDemo` | 99 | `demo` | Disabled demo test to showcase failure screenshots & retries |
| `TC_PROD_001` | `ProductsTests` | `testProductListDisplaysSixItems` | 1 | `smoke`, `regression` | Catalog renders all 6 inventory items |
| `TC_PROD_002` | `ProductsTests` | `testSortProductsNameAToZ` | 2 | `regression` | Verifies ascending alphabetical sort (A to Z) |
| `TC_PROD_003` | `ProductsTests` | `testSortProductsNameZToA` | 3 | `regression` | Verifies descending alphabetical sort (Z to A) |
| `TC_PROD_004` | `ProductsTests` | `testSortProductsPriceLowToHigh` | 4 | `regression` | Verifies ascending price sort (low to high) |
| `TC_PROD_005` | `ProductsTests` | `testSortProductsPriceHighToLow` | 5 | `regression` | Verifies descending price sort (high to low) |
| `TC_PROD_006` | `ProductsTests` | `testProductDetailsDisplay` | 6 | `regression` | Verifies name, price, and description on Product Details page |
| `TC_PROD_007` | `ProductsTests` | `testAddToCartUpdatesBadge` | 7 | `smoke`, `regression` | Adding product updates header cart badge and button text |
| `TC_PROD_008` | `ProductsTests` | `testRemoveFromCartUpdatesBadgeBack` | 8 | `regression` | Removing product clears cart badge and restores button text |
| `TC_CART_001` | `CartTests` | `testAddMultipleItemsAndVerifyCart` | 1 | `smoke`, `regression` | Adds multiple products and verifies cart contents |
| `TC_CART_002` | `CartTests` | `testRemoveItemFromCartPage` | 2 | `regression` | Removes an item from Cart page and verifies badge decrement |
| `TC_CART_003` | `CartTests` | `testContinueShoppingNavigation` | 3 | `regression` | Continue Shopping button returns to Products page |
| `TC_CART_004` | `CartTests` | `testCartPersistsAcrossPageNavigation` | 4 | `regression` | Cart state persists across page transitions |
| `TC_CHK_001` | `CheckoutTests` | `testCheckoutWithValidData` | 1 | `smoke`, `regression` | JSON-driven valid checkout completes order (2 datasets) |
| `TC_CHK_002` | `CheckoutTests` | `testCheckoutMissingFirstName` | 2 | `regression` | Missing first name shows validation error |
| `TC_CHK_003` | `CheckoutTests` | `testCheckoutMissingLastName` | 3 | `regression` | Missing last name shows validation error |
| `TC_CHK_004` | `CheckoutTests` | `testCheckoutMissingPostalCode` | 4 | `regression` | Missing postal code shows validation error |
| `TC_CHK_005` | `CheckoutTests` | `testCancelCheckoutReturnsToCart` | 5 | `regression` | Cancelling checkout info returns to Cart page |
| `TC_CHK_006` | `CheckoutTests` | `testCheckoutOverviewTotalsCalculation` | 6 | `regression` | `SoftAssert` verification of item sum, 8% tax, and grand total |
| `TC_E2E_001` | `EndToEndTests` | `testCompletePurchaseAndLogoutFlow` | 1 | `smoke`, `e2e` | Full flow: login, sort, add 2 items, checkout, confirm, back, logout |
| `TC_E2E_002` | `EndToEndTests` | `testPurchaseFromProductDetailsFlow` | 2 | `e2e`, `regression` | End-to-end purchase starting from Product Details view |

---

## Design Decisions

- **Page Object Model with `By` Locators (No `PageFactory`)**: Keeps locators decoupled from test logic, avoids `PageFactory` proxy overhead/stale cache issues on dynamic React SPAs, and makes fluent page-transition chaining explicit.
- **`ThreadLocal<WebDriver>` & `ThreadLocal<ExtentTest>`**: Ensures zero shared mutable state when TestNG runs classes in parallel across multiple threads.
- **Explicit Waits Only (`WaitUtils`)**: Eliminates brittle `Thread.sleep` calls and implicit-explicit wait conflicts; includes targeted `StaleElementReferenceException` resilience for React DOM re-renders.
- **Global `RetryAnalyzer` via `IAnnotationTransformer`**: Applies configurable retries across all tests without cluttering `@Test` annotations with `retryAnalyzer = ...`.

---

## Future Improvements

- **Selenium Grid / Docker (`RemoteWebDriver`)**: Add a `remoteUrl` configuration option in `DriverFactory` for containerized cross-browser scaling.
- **Allure Reporting Integration**: Optional Allure listener alongside Extent Reports for historical trend analytics.
- **API Precondition Seeding / Health Check**: Add a REST Assured check to verify target availability before launching browser sessions.
- **Visual Regression Testing**: Integrate pixel-diff checks (e.g., AShot) for critical checkout screens.
