# 🛒 Amazon SDET Automation Framework

> **End-to-end Selenium + Java + TestNG + CI/CD framework for Amazon.in**
> Built with industry-standard patterns — ready to show in interviews.

---

## 📁 Project Structure

```
amazon-sdet-framework/
│
├── src/
│   ├── main/java/com/amazon/
│   │   ├── config/
│   │   │   └── ConfigReader.java          # Reads config.properties (Singleton)
│   │   ├── pages/
│   │   │   ├── BasePage.java              # Parent POM with all WebDriver utils
│   │   │   ├── HomePage.java              # Amazon home page
│   │   │   ├── SearchResultsPage.java     # Search results page
│   │   │   ├── ProductDetailPage.java     # Product detail page (PDP)
│   │   │   ├── CartPage.java              # Shopping cart page
│   │   │   └── SignInPage.java            # Sign In / authentication page
│   │   ├── utils/
│   │   │   ├── DriverManager.java         # ThreadLocal WebDriver (parallel-safe)
│   │   │   ├── RetryAnalyzer.java         # Auto-retry on flaky tests
│   │   │   └── ScreenshotUtils.java       # Screenshot capture utility
│   │   └── listeners/
│   │       ├── TestListener.java          # ITestListener for reports + screenshots
│   │       └── ExtentReportManager.java   # Extent HTML reports (Singleton + ThreadLocal)
│   │
│   └── test/
│       ├── java/com/amazon/tests/
│       │   ├── BaseTest.java              # @Before/@After setup for all tests
│       │   ├── HomePageTest.java          # TC_HP_001 to TC_HP_005
│       │   ├── SearchTest.java            # TC_SR_001 to TC_SR_007 (DataProvider)
│       │   ├── ProductDetailTest.java     # TC_PD_001 to TC_PD_006
│       │   ├── CartTest.java              # TC_CT_001 to TC_CT_003
│       │   └── SignInTest.java            # TC_SI_001 to TC_SI_004
│       └── resources/
│           ├── config.properties          # All config values (URLs, timeouts, etc.)
│           ├── smoke-suite.xml            # Smoke test suite (fast, ~3-5 min)
│           ├── regression-suite.xml       # Full regression suite (parallel)
│           └── log4j2.xml                 # Logging configuration
│
├── reports/
│   ├── extent/                            # HTML test reports (auto-generated)
│   ├── screenshots/                       # Failure screenshots (auto-captured)
│   └── logs/                             # automation.log (rolling file)
│
├── .github/workflows/
│   └── ci-cd.yml                         # GitHub Actions CI/CD pipeline
│
├── pom.xml                               # Maven dependencies + build config
└── README.md
```

---

## ⚙️ Tech Stack

| Technology        | Purpose                              | Version  |
|-------------------|--------------------------------------|----------|
| Java              | Programming language                 | 11       |
| Selenium WebDriver| Browser automation                   | 4.18.1   |
| TestNG            | Test framework + parallel execution  | 7.9.0    |
| WebDriverManager  | Auto browser driver management       | 5.7.0    |
| ExtentReports     | HTML test reports                    | 5.1.1    |
| Log4j2            | Logging                              | 2.22.1   |
| Jackson           | JSON data handling                   | 2.16.1   |
| Maven             | Build & dependency management        | 3.x      |
| GitHub Actions    | CI/CD pipeline                       | —        |

---

## 🚀 Quick Start

### Prerequisites
- Java 11+
- Maven 3.6+
- Google Chrome (latest)
- Git

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/amazon-sdet-framework.git
cd amazon-sdet-framework
```

### 2. Run Smoke Tests (headless)
```bash
mvn test -Psmoke -Dheadless=true
```

### 3. Run Full Regression
```bash
mvn test -Pregression -Dheadless=true
```

### 4. Run with a Specific Browser
```bash
mvn test -Psmoke -Dbrowser=firefox -Dheadless=true
```

### 5. Run a Single Test Class
```bash
mvn test -Dtest=SearchTest -Dheadless=true
```

### 6. Run with Visible Browser (for debugging)
```bash
mvn test -Psmoke -Dheadless=false
```

---

## 📊 Test Suites

| Suite       | Groups     | When to Run            | Approx Time |
|-------------|------------|------------------------|-------------|
| smoke-suite | smoke      | Every PR / push        | 3–5 min     |
| regression  | smoke+regression | Merge to main / nightly | 10–15 min |

---

## 🔁 CI/CD Pipeline (GitHub Actions)

```
PR opened / push to develop
        │
        ▼
  ┌─────────────┐
  │  BUILD JOB  │  ← Compile & validate
  └──────┬──────┘
         │ passes
         ▼
  ┌──────────────┐
  │  SMOKE TESTS │  ← Fast feedback (~3-5 min, headless Chrome)
  └──────┬───────┘
         │ passes
         ▼
  ┌───────────────────┐
  │  REGRESSION TESTS │  ← Full suite (merge to main / nightly only)
  └───────────────────┘
         │
         ▼
  ┌──────────────┐
  │    NOTIFY    │  ← Upload reports + screenshots as artifacts
  └──────────────┘
```

**Manual trigger:** Go to Actions → Amazon SDET Framework → Run workflow → choose suite + browser.

---

## 🎯 Design Patterns Used

### Page Object Model (POM)
Every web page = one Java class. Locators live in the page class only.
```
Test → Page Object → BasePage → WebDriver
```

### ThreadLocal WebDriver
```java
// DriverManager.java
private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
```
Each parallel test thread gets its own browser. No race conditions.

### Singleton Reports
```java
// ExtentReportManager.java
if (extentReports == null) {
    extentReports = new ExtentReports();  // Created once, shared across tests
}
```

---

## 🧪 Test Cases Overview

| Test ID   | Description                                  | Group      |
|-----------|----------------------------------------------|------------|
| TC_HP_001 | Verify page title contains 'Amazon'          | smoke      |
| TC_HP_002 | Verify Amazon logo is displayed              | smoke      |
| TC_HP_003 | Verify search box is visible                 | smoke      |
| TC_HP_004 | Verify navigation to Sign In page            | regression |
| TC_HP_005 | Verify navigation to Cart page               | regression |
| TC_SR_001 | Search returns results for 'laptop'          | smoke      |
| TC_SR_002 | Search keyword shown in results label        | regression |
| TC_SR_003 | Data-driven search (laptop/mobile/headphones)| regression |
| TC_SR_004 | Invalid search shows appropriate message     | regression |
| TC_SR_005 | Click first result opens product page        | smoke      |
| TC_SR_006 | Sort by Price: Low to High works             | regression |
| TC_SR_007 | Pagination: next page loads results          | regression |
| TC_PD_001 | Product title is displayed                   | smoke      |
| TC_PD_002 | Product price is displayed                   | smoke      |
| TC_PD_003 | Product image is displayed                   | regression |
| TC_PD_004 | Add to Cart button present (in-stock)        | smoke      |
| TC_PD_005 | Product feature bullets present              | regression |
| TC_PD_006 | Star rating is displayed                     | regression |
| TC_CT_001 | Empty cart page loads correctly              | smoke      |
| TC_CT_002 | Cart URL contains 'cart'                     | smoke      |
| TC_CT_003 | Cart subtotal visible when items present     | regression |
| TC_SI_001 | Sign In page loads correctly                 | smoke      |
| TC_SI_002 | Error shown for invalid email                | regression |
| TC_SI_003 | Email field accepts input                    | regression |
| TC_SI_004 | Sign In page URL is correct                  | smoke      |

---

## 🏆 Interview Talking Points

When asked **"Walk me through your framework"**, cover these 5 things:

1. **POM + BasePage** — "All locators are in Page Objects. BasePage has all reusable WebDriver actions with explicit waits — no raw driver calls in test classes."

2. **ThreadLocal DriverManager** — "DriverManager uses ThreadLocal<WebDriver> so parallel test threads each get their own browser instance. This is critical for parallel execution."

3. **TestNG Groups + DataProvider** — "I separate smoke and regression groups. DataProvider drives data-driven tests — one method, multiple data sets, no code duplication."

4. **ITestListener + ExtentReports** — "TestListener hooks into onTestFailure to automatically capture screenshots and embed them in the Extent HTML report."

5. **CI/CD Pipeline** — "GitHub Actions runs smoke tests on every PR (fast feedback), and full regression on merge to main. Headless Chrome in Ubuntu. Reports uploaded as artifacts."

---

## 🔧 Git Workflow

```bash
# Feature branch workflow
git checkout -b feature/TC_SR_008-filter-by-brand

# Stage and commit
git add .
git commit -m "feat: add TC_SR_008 - verify filter by brand on search results"

# Push and raise PR
git push origin feature/TC_SR_008-filter-by-brand
# → GitHub Actions smoke suite runs automatically on PR
```

**Branch naming convention:**
- `feature/TC_XXX-description` — new test cases
- `fix/TC_XXX-description` — fixing broken tests
- `refactor/page-name` — refactoring page objects

---

## 📬 Author
Built as a portfolio framework for SDET interviews.
Java 11 | Selenium 4 | TestNG 7 | GitHub Actions
"# Amazon" 
