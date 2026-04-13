# 📱 Master Appium Framework

> **Cross-platform mobile test automation for Android & iOS**  one codebase, any device, any environment.

[![Java](https://img.shields.io/badge/Java-11+-orange?logo=java)](https://www.oracle.com/java/)
[![Appium](https://img.shields.io/badge/Appium-8.6.0-purple?logo=appium)](https://appium.io/)
[![TestNG](https://img.shields.io/badge/TestNG-7.8.0-green)](https://testng.org/)
[![BrowserStack](https://img.shields.io/badge/BrowserStack-Supported-blue?logo=browserstack)](https://browserstack.com/)
[![CI](https://img.shields.io/badge/CI-GitHub_Actions-black?logo=github-actions)](https://github.com/features/actions)

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Setup & Configuration](#setup--configuration)
- [Running Tests](#running-tests)
- [Device Matrix](#device-matrix)
- [Adding a New Test](#adding-a-new-test)
- [Reporting](#reporting)
- [CI/CD](#cicd)
- [Known Issues & Roadmap](#known-issues--roadmap)
- [Author](#author)

---

## Overview

The Master Appium Framework is a production-grade, data-driven mobile automation framework. A single test class runs on both **Android** and **iOS** without code changes, driven by an Excel device matrix that controls what device, platform, and execution environment each test thread uses.

**Key capabilities:**

- **Truly cross-platform**: Android (UiAutomator2) and iOS (XCUITest) with shared test code
- **Three execution modes**: Local devices/emulators and BrowserStack cloud
- **Parallel execution**: ThreadLocal driver management enables concurrent multi-device runs
- **Data-driven**: Excel-based device matrix; each row = one parallel thread
- **Performance testing**: CPU/memory monitoring + Firebase Crashlytics crash detection
- **Rich reporting**: ExtentReports HTML with auto-screenshots on failure, BrowserStack session marking
- **Resilient**:   Configurable retry on flaky tests

---

## Architecture

```
┌─────────────────────────────────────────────────┐
│           TEST LAYER  (tests.*)                 │
│  LoginTest | CartTest | DrawingTest | PerfTest  │
└───────────────────┬─────────────────────────────┘
                    │ calls
┌───────────────────▼─────────────────────────────┐
│         PAGE OBJECT LAYER  (pages.*)            │
│  BasePage | LoginPage | ProductPage | CartPage  │
└───────────────────┬─────────────────────────────┘
                    │ uses
┌───────────────────▼─────────────────────────────┐
│           UTILITY LAYER  (utils.*)              │
│  WebUtils | WaitUtils | GestureUtils | JSONUtils│
│  ScreenshotUtils | PerformanceUtils | Firebase  │
└───────────────────┬─────────────────────────────┘
                    │ operates through
┌───────────────────▼─────────────────────────────┐
│         DRIVER LAYER  (driver.* + base.*)       │
│  DriverManager (ThreadLocal) | DriverFactory    │
│  DriverInitializer | AppiumServer | ConfigReader│
└───────────────────┬─────────────────────────────┘
                    │ reads / connects to
┌───────────────────▼─────────────────────────────┐
│               INFRASTRUCTURE                    │
│  config.properties | android/ios_locators.json  │
│  devices.xlsx | GitHub Actions | BrowserStack   │
└─────────────────────────────────────────────────┘
```

### Driver flow per test

```
TestNG @DataProvider (devices.xlsx)
    │
    ▼
BaseTest.setUp()
    │
    ├── execType=LOCAL/CI  →  AppiumServer.start()  →  DriverFactory.createLocalDriver()
    └── execType=BROWSERSTACK  ──────────────────────→  DriverFactory.createBrowserStackDriver()
                                                              │
                                                         DriverManager.setDriver()  [ThreadLocal]
                                                              │
                                                         Test method runs
                                                              │
                                                         BaseTest.tearDown()
                                                         └── screenshot on fail
                                                         └── BrowserStack session mark
                                                         └── driver.quit()
                                                         └── AppiumServer.stop()
```

---

## Tech Stack

| Component | Library / Tool | Version |
|-----------|---------------|---------|
| Mobile automation | Appium Java Client | 8.6.0 |
| WebDriver foundation | Selenium Java | 4.13.0 |
| Test runner | TestNG | 7.8.0 |
| Build tool | Maven | 3.x |
| Reporting | ExtentReports (Spark) | 5.0.9 |
| Logging | Log4j2 | 2.20.0 |
| Locator parsing | Jackson Databind | 2.17.0 |
| Excel data provider | Apache POI | 5.2.5 |
| Crash detection | Firebase Admin SDK | 9.2.0 |
| Boilerplate reduction | Lombok | 1.18.32 |
| Cloud devices | BrowserStack Automate | — |
| CI/CD | GitHub Actions | — |

---

## Prerequisites

### Required installs

| Tool | Version | Install |
|------|---------|---------|
| JDK | 11+ | [adoptium.net](https://adoptium.net/) |
| Maven | 3.8+ | [maven.apache.org](https://maven.apache.org/) |
| Node.js | 18+ | [nodejs.org](https://nodejs.org/) |
| Appium | 2.x | `npm install -g appium` |
| UiAutomator2 driver | latest | `appium driver install uiautomator2` |
| XCUITest driver | latest | `appium driver install xcuitest` |

### For Android (local)

- Android Studio with SDK Platform Tools on `PATH`
- A connected device (`adb devices`) or a running emulator

### For iOS (local)

- macOS with Xcode installed
- Simulator or a provisioned real device

### For BrowserStack

- A BrowserStack account
- App uploaded to BrowserStack App Automate; note the `bs://` URL

---

## Project Structure

```
MasterAppiumFramework/
├── src/
│   ├── main/java/
│   │   ├── base/
│   │   │   ├── BaseTest.java          # Lifecycle: setUp, tearDown, device matrix provider
│   │   │   ├── AppiumServer.java      # Starts/stops local Appium server per thread
│   │   │   └── ConfigReader.java      # Loads config.properties; env-var override support
│   │   ├── driver/
│   │   │   ├── DriverManager.java     # ThreadLocal<AppiumDriver> — parallel-safe storage
│   │   │   ├── DriverFactory.java     # Builds Android/iOS capabilities for local & BS
│   │   │   └── DriverInitializer.java # Orchestrates server + driver creation
│   │   ├── enums/
│   │   │   ├── Platform.java          # ANDROID, IOS
│   │   │   └── ExecutionType.java     # LOCAL, CI, BROWSERSTACK
│   │   ├── pages/
│   │   │   ├── BasePage.java          # Auto-loads platform-specific locator JSON
│   │   │   ├── LoginPage.java
│   │   │   ├── ProductPage.java
│   │   │   ├── CartPage.java
│   │   │   ├── DrawingPage.java
│   │   │   └── ArticlesPage.java
│   │   ├── retry/
│   │   │   └── RetryAnalyzer.java     # Retries flaky tests (count from config)
│   │   └── utils/
│   │       ├── functional/
│   │       │   ├── WebUtils.java      # click, type, getText (platform-aware)
│   │       │   ├── WaitUtils.java     # Explicit waits (presence, visibility, clickability)
│   │       │   ├── GestureUtils.java  # scroll, swipe, tap, longPress, dragNDrop (W3C Actions)
│   │       │   ├── JSONUtils.java     # Loads locator JSON, converts to By
│   │       │   ├── ScreenshotUtils.java
│   │       │   ├── ExcelUtils.java    # Reads devices.xlsx device matrix
│   │       │   └── LoggerUtils.java
│   │       └── Performance/
│   │           ├── PerformanceUtils.java  # Timer, CPU%, memory KB (Android)
│   │           └── FirebaseUtils.java     # Crash + ANR detection via logcat
│   └── test/
│       ├── java/
│       │   ├── reporting/
│       │   │   ├── ExtentManager.java      # Singleton ExtentReports setup
│       │   │   ├── ExtentTestManager.java  # ThreadLocal<ExtentTest> for parallel reports
│       │   │   └── ExtentListener.java     # TestNG listener: logs pass/fail, attaches screenshots
│       │   └── tests/
│       │       ├── LoginTest.java
│       │       ├── CartTest.java
│       │       ├── DrawingTest.java
│       │       └── PerformanceTest.java
│       └── resources/
│           ├── config.properties          # All framework configuration
│           ├── log4j2.xml
│           ├── locators/
│           │   ├── android_locators.json  # Element locators for Android
│           │   └── ios_locators.json      # Element locators for iOS
│           └── testdata/
│               └── devices.xlsx          # Device matrix (Sheet1=local, Sheet2=BrowserStack)
├── testng.xml                # Main suite — parallel execution via device matrix
├── testng-local.xml          # Local device suite
├── testng-ci.xml             # CI emulator suite
├── testng-browserstack.xml   # BrowserStack cloud suite
├── testng-performance.xml    # Performance tests only
├── pom.xml
```

---

## Setup & Configuration

### 1. Clone and build

```bash
git clone https://github.com/your-org/MasterAppiumFramework.git
cd MasterAppiumFramework
mvn clean install -DskipTests
```

### 2. Configure `config.properties`

Located at `src/test/resources/config.properties`.

```properties
# ── Execution environment ──────────────────────────────────────────────────
execution.env=local                   # local | ci | browserstack

# ── Appium server (local/CI only) ─────────────────────────────────────────
appium.js.path=/usr/local/lib/node_modules/appium/build/lib/main.js
node.executable.path=/usr/local/bin/node
server.timeout=30
server.loglevel=error
server.allow_insecure=chromedriver_autodownload

# ── Android ───────────────────────────────────────────────────────────────
android.automationName=UiAutomator2
android.appPackage=com.swaglabsmobileapp
android.appActivity=com.swaglabsmobileapp.SplashActivity

# ── iOS ───────────────────────────────────────────────────────────────────
ios.automationName=XCUITest
ios.bundleId=com.saucelabs.SwagLabsMobileApp

# ── BrowserStack (set credentials as env vars — never commit them) ─────────
# export BS_USERNAME=your_username
# export BS_ACCESSKEY=your_access_key
bs.android.app=bs://<your-android-app-hash>
bs.ios.app=bs://<your-ios-app-hash>
bs.project=MasterAppiumFramework
bs.build=Build-1.0

# ── Device matrix ─────────────────────────────────────────────────────────
device.matrix.sheet=Sheet1            # Sheet1=local, Sheet2=BrowserStack

# ── Waits & retries ───────────────────────────────────────────────────────
wait.timeout.seconds=60
retry.max.count=2
```

> **Security:** Never commit BrowserStack credentials to source control. Set `BS_USERNAME` and `BS_ACCESSKEY` as OS environment variables or GitHub Secrets. `ConfigReader.getOrThrow()` checks environment variables before falling back to the config file.

### 3. Update the device matrix

Open `src/test/resources/testdata/devices.xlsx`, **Sheet1** for local, **Sheet2** for BrowserStack:

| platform | deviceName | platformVersion | executionType | port |
|----------|-----------|-----------------|--------------|------|
| android | Pixel_7_Emulator | | local | 4723 |
| ios | iPhone 16 | 18.0 | local | 4725 |

Each row becomes one parallel test thread.

### 4. Update locator files

Locators live in JSON, separate from code. Edit when selectors change — no recompilation needed.

```json
// android_locators.json
{
  "userName":    { "type": "accessibilityId", "value": "test-Username" },
  "loginButton": { "type": "accessibilityId", "value": "test-LOGIN" },
  "product":     { "type": "xpath",           "value": "//android.widget.TextView[@text='PRODUCTS']" }
}
```

Supported `type` values: `accessibilityId`, `xpath`, `id`.

---

## Running Tests

### Local (emulator or real device)

```bash
# Make sure your emulator is running or device is connected
adb devices

# Run with local suite
mvn clean test -DsuiteXmlFile=testng-local.xml

# Override sheet name via command line (no config edit needed)
mvn clean test -DsuiteXmlFile=testng-local.xml -Ddevice.matrix.sheet=Sheet1
```

### BrowserStack cloud

```bash
# Set credentials first
export BS_USERNAME=your_username
export BS_ACCESSKEY=your_access_key

mvn clean test -DsuiteXmlFile=testng-browserstack.xml -Ddevice.matrix.sheet=Sheet2
```

### CI mode (GitHub Actions emulator)

```bash
mvn clean test -DsuiteXmlFile=testng-ci.xml
```

### Performance tests only

```bash
mvn clean test -DsuiteXmlFile=testng-performance.xml
```

### All tests with parallel execution

```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

---

## Device Matrix

The device matrix Excel file (`devices.xlsx`) drives which devices run and how. TestNG's `@DataProvider` reads the active sheet and spins up one parallel thread per row.

| Column | Description | Example values |
|--------|-------------|----------------|
| `platform` | Target OS | `android`, `ios` |
| `deviceName` | Device or emulator name | `Pixel_7_Emulator`, `iPhone 16` |
| `platformVersion` | OS version (BrowserStack only) | `13.0`, `17` |
| `executionType` | Where to run | `local`, `ci`, `browserstack` |
| `port` | Appium server port (local only) | `4723`, `4725` |

**Sheet1** — local/CI rows (leave `platformVersion` and `port` blank for CI rows)  
**Sheet2** — BrowserStack rows (leave `port` blank)

Switch between them via `config.properties` or a Maven flag:

```bash
-Ddevice.matrix.sheet=Sheet1   # local
-Ddevice.matrix.sheet=Sheet2   # BrowserStack
```

---

## Adding a New Test

### Step 1 — Add locators

```json
// android_locators.json
"checkoutButton": { "type": "accessibilityId", "value": "test-CHECKOUT" }

// ios_locators.json
"checkoutButton": { "type": "accessibilityId", "value": "test-CHECKOUT" }
```

### Step 2 — Create a page class

```java
package pages;

import org.openqa.selenium.By;
import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import static utils.functional.WaitUtils.waitForClickability;

public class CheckoutPage extends BasePage {

    By checkoutButton;

    public CheckoutPage() {
        checkoutButton = JSONUtils.getLocator(locators, "checkoutButton");
    }

    public void clickCheckout() {
        waitForClickability(checkoutButton).click();
    }
}
```

### Step 3 — Create a test class

```java
package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.LoginPage;
import reporting.ExtentListener;
import retry.RetryAnalyzer;

@Listeners(ExtentListener.class)
public class CheckoutTest extends BaseTest {

    @Test(dataProvider = "deviceMatrix", retryAnalyzer = RetryAnalyzer.class)
    public void checkoutFlow(String platform, String deviceName,
                             String platformVersion, String executionType,
                             String port) throws InterruptedException {

        LoginPage loginPage       = new LoginPage();
        CartPage cartPage         = new CartPage();
        CheckoutPage checkoutPage = new CheckoutPage();

        loginPage.loginToApp();
        cartPage.clickOnCartButton();
        checkoutPage.clickCheckout();
    }
}
```

### Step 4 — Register in a TestNG suite

```xml
<test name="AllDevicesExecution">
    <classes>
        <class name="tests.CartTest"/>
        <class name="tests.CheckoutTest"/>
    </classes>
</test>
```

---

## Reporting

After each run, an HTML report is generated at:

```
report/ExtentReport.html
```

The report includes:

- Pass/fail/skip status per test
- Execution duration per test
- Auto-attached screenshot on failure
- System info: OS, Java version, device, platform version, app package
- Dark-themed UI (readable on CI screens)

**BrowserStack runs** additionally mark sessions as `passed`/`failed` in the BrowserStack Automate dashboard, with video replay and device logs available.

---

## CI/CD

The GitHub Actions workflow (`.github/workflows/mobiletests.yaml`) triggers on push to `main`:

1. Checkout code
2. Set up Java 17 and Node 18
3. Install Appium 2 and UiAutomator2 driver
4. Launch Android emulator (API 30, x86_64, Pixel profile)
5. Run tests via Maven
6. Upload `report/ExtentReport.html` as a build artifact

To add BrowserStack credentials to CI:

1. Go to **Settings → Secrets → Actions** in your GitHub repository
2. Add `BS_USERNAME` and `BS_ACCESSKEY`
3. Reference them in the workflow:

```yaml
env:
  BS_USERNAME: ${{ secrets.BS_USERNAME }}
  BS_ACCESSKEY: ${{ secrets.BS_ACCESSKEY }}
```

---

## Known Issues & Roadmap

### Known Issues

| Issue | Impact | Fix |
|-------|--------|-----|
| `initPageObjects()` is never called by `BaseTest` | Tests that override it don't benefit from the hook | Add `initPageObjects()` at end of `setUp()` |
| `Thread.sleep()` in scroll loops | Increases test runtime; fragile on slow devices | Replace with `FluentWait` polling |
| BrowserStack credentials in `config.properties` | Security risk if file is committed | Use env vars; remove file entries |
| `utils/Performance` package uses capital `P` | Violates Java naming convention | Rename to `utils.performance` |

### Roadmap

- [ ] iOS support for `PerformanceUtils` (currently Android-only)
- [ ] Allure Reports integration for trend dashboards
- [ ] SauceLabs as a second cloud provider option
- [ ] TestRail integration for automatic result publishing
- [ ] Config validation at startup (fail fast if required keys are missing)
- [ ] Docker setup for Appium + Android emulator (containerised CI)
- [ ] AI-based self-healing locators

---

## Author

**Supreet Kaur** — QA Architect

---

*Built with Java and Appium*
