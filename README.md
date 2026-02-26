# SauceLabs Android UI Automation

End-to-end UI automation suite for the SauceLabs demo Android application, built with **Espresso** and **Kotlin**, following the **Page Object Model** pattern.

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Project Setup](#project-setup)
3. [Running the Tests](#running-the-tests)
4. [Project Structure](#project-structure)
5. [Design Overview](#design-overview)
6. [Mock Server & Cassette Pattern](#mock-server--cassette-pattern)
7. [Assumptions](#assumptions)

---

## Prerequisites

| Tool | Version |
|---|---|
| Android Studio | Ladybug (2024.2) or newer |
| JDK | 11 |
| Android SDK | API 36 (compile), API 26+ (min) |
| Android Emulator / Device | API 26+ |
| Gradle | Wrapper included (`./gradlew`) |

---

## Project Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd SauceLabs
```

### 2. Install the APK under test

The test suite instruments a pre-built APK. Install it on your emulator or device before running:

```bash
adb install path/to/SauceLabs.apk
```

### 3. Verify device connectivity

```bash
adb devices
```

Ensure exactly one device or emulator is listed as `device`.

### 4. Sync dependencies

```bash
./gradlew dependencies
```

---

## Running the Tests

### Run all instrumented tests (command line)

```bash
./gradlew connectedAndroidTest
```

### Run a specific test class

```bash
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.saucelabs.sampleapp.tests.regression.CheckoutFlowTest
```

### Run a specific test method

```bash
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.saucelabs.sampleapp.tests.regression.CheckoutFlowTest#testEntireFlow
```

### Run from Android Studio

1. Open the project in Android Studio.
2. Navigate to `app/src/androidTest/.../tests/regression/CheckoutFlowTest.kt`.
3. Click the ▶ gutter icon next to `testEntireFlow()`.
4. Select your connected device or emulator.

### Test results

HTML reports are generated at:

```
app/build/reports/androidTests/connected/index.html
```

---

## Project Structure

```
app/src/androidTest/
├── assets/
│   ├── cassettes/
│   │   └── checkout_flow.json      # Recorded API interactions for the full flow
│   └── mock/                       # Individual fixture files (reference)
│       ├── login_success.json
│       ├── products_list.json
│       └── ...
│
└── java/com/saucelabs/sampleapp/
    ├── base/
    │   └── BaseTest.kt             # @Before/@After lifecycle, UiDevice, CassettePlayer
    │
    ├── pages/                      # Page Object Model
    │   ├── BasePage.kt             # Generic base — verify(), self(), Espresso helpers
    │   ├── LoginPage.kt
    │   ├── ProductsPage.kt
    │   ├── ProductDetailPage.kt
    │   ├── CartPage.kt
    │   ├── CheckoutPage.kt
    │   ├── CheckoutOverviewPage.kt
    │   └── OrderConfirmationPage.kt
    │
    ├── mock/
    │   ├── MockServerManager.kt    # Thin MockWebServer wrapper (lifecycle + enqueue)
    │   └── CassettePlayer.kt      # Loads cassette JSON and bulk-enqueues all responses
    │
    ├── tests/
    │   └── regression/
    │       └── CheckoutFlowTest.kt # E2E checkout test
    │
    └── utils/
        ├── TestDataProvider.kt     # Centralised credentials and test data
        ├── WaitUtils.kt            # Espresso / UIAutomator wait helpers
        └── RecyclerViewUtils.kt    # Custom ViewAction for RecyclerView child clicks
```

---

## Design Overview

### Page Object Model with `BasePage<T>`

All screens extend `BasePage<T>` — a self-referential generic that provides:

- **Auto-verification on construction** — every `Page<T>()` call immediately asserts the screen is visible via an abstract `verify()` method. If navigation fails, the test fails before any action is attempted.
- **Fluent API within a page** — same-screen actions return `T`, enabling chaining (`.enterUsername().enterPassword()`).
- **Decoupled navigation** — actions that leave a page return `Unit`. The test explicitly declares the next screen with `Page<NextPage>()`, making the flow readable and keeping pages independent of each other.

```kotlin
// Test reads exactly like the user journey
Page<LoginPage>().enterUsername("user").enterPassword("pass").clickSignIn()
Page<ProductsPage>().selectFirstProduct()
Page<ProductDetailPage>().goBack()
// ...
```

### `Page<T>()` Factory

A top-level inline function that instantiates any concrete page via reflection:

```kotlin
inline fun <reified T : BasePage<T>> Page(): T =
    T::class.java.getDeclaredConstructor().newInstance()
```

This triggers `init { verify() }` automatically — no explicit assertion call is ever needed in tests.

### Cassette / VCR Pattern

API responses for a complete flow are stored in a single JSON **cassette** file (`assets/cassettes/<flow>.json`). At test startup, `CassettePlayer` reads the file and bulk-enqueues every response into `MockWebServer` in recorded order:

```kotlin
cassettePlayer.load("checkout_flow.json")  // all responses queued at once
```

Adding a new scenario requires only a new cassette file — no code changes.

### Separation of Concerns

| Layer | Responsibility |
|---|---|
| `BasePage<T>` | Screen state verification, Espresso helpers |
| Concrete pages | Locators + actions scoped to one screen |
| `BaseTest` | App launch, device handle, mock server lifecycle |
| `CassettePlayer` | Response loading and replay |
| `TestDataProvider` | All test data in one place (no magic strings in tests) |
| `RecyclerViewUtils` | Reusable ViewAction for RecyclerView child interactions |

---

## CI Integration

### Sharding — parallel execution

The regression suite is designed to run across multiple shards simultaneously, reducing total execution time linearly with the number of shards. Each shard receives a subset of tests determined by the runner.

**Run shard `i` of `N` total shards:**

```bash
./gradlew connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.numShards=3 \
  -Pandroid.testInstrumentationRunnerArguments.shardIndex=0
```

**GitHub Actions — parallel matrix example:**

```yaml
jobs:
  test:
    strategy:
      matrix:
        shard: [0, 1, 2]
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Run shard ${{ matrix.shard }}
        run: |
          ./gradlew connectedAndroidTest \
            -Pandroid.testInstrumentationRunnerArguments.numShards=3 \
            -Pandroid.testInstrumentationRunnerArguments.shardIndex=${{ matrix.shard }}
```

Each matrix job runs on its own emulator instance in parallel. The total suite time equals the slowest shard.

---

### Retry on failure

`BaseTest` applies a `RetryRule(maxAttempts = 2)` to every test. A flaky test is retried up to **2 times** before being reported as failed. Each retry attempt is logged with `RetryRule` tag for traceability.

The attempt count can be overridden per CI environment via an instrumentation argument:

```bash
adb shell am instrument \
  -e retry_count 3 \
  -w com.saucelabs.sampleapp.test/androidx.test.runner.AndroidJUnitRunner
```

---

### Screenshots on failure

`BaseTest` applies a `ScreenshotRule` (outer rule, wraps retry) that captures a PNG after all retry attempts are exhausted. Screenshots are saved to:

```
/sdcard/test-screenshots/<TestClass>/<methodName>_<yyyyMMdd_HHmmss>.png
```

**Pull screenshots from the device after a CI run:**

```bash
adb pull /sdcard/test-screenshots ./screenshots
```

**GitHub Actions — collect screenshots as artefacts:**

```yaml
      - name: Pull screenshots
        if: failure()
        run: adb pull /sdcard/test-screenshots ./screenshots

      - uses: actions/upload-artifact@v4
        if: failure()
        with:
          name: test-screenshots-shard-${{ matrix.shard }}
          path: screenshots/
```

Screenshots are only produced for failed tests and are always uploaded even when the step is marked as failed (`if: failure()`).

---



### Cassette format

```json
{
  "name": "checkout_flow",
  "recordedAt": "2026-02-26T22:00:00Z",
  "interactions": [
    {
      "request":  { "method": "POST", "path": "/api/login" },
      "response": { "status": 200, "headers": { "Content-Type": "application/json" }, "body": { ... } }
    }
  ]
}
```

### Adding a new cassette

1. Record the flow against a real backend (capture request/response pairs).
2. Save the file as `app/src/androidTest/assets/cassettes/<test_name>.json`.
3. In your test class call `cassettePlayer.load("<test_name>.json")` before the first `Page<T>()`.

> **Note:** For the mock server to intercept the app's network traffic, the APK's base URL must be configurable (e.g., via a debug `BuildConfig` flag or an `Intent` extra) and set to `mockServer.baseUrl` before the app launches. If the APK is not configurable, the cassette serves as a living contract document for the expected API responses.

---

## Assumptions

1. **APK package name** — assumed to be `com.saucelabs.sampleapp`. Update `applicationId` in `app/build.gradle.kts` if the APK uses a different package.
2. **UI locators** — element identifiers are based on visible text and hint labels (`withText`, `withHint`) as observed from the app's UI. They may need updating after an APK version change; use `uiautomatorviewer` or Android Studio's Layout Inspector to verify.
3. **RecyclerView** — the products list is assumed to be the only visible `RecyclerView` on the Products screen. `isAssignableFrom(RecyclerView::class.java)` is used since no resource ID is available from the external APK.
4. **Scroll behaviour** — `ViewActions.scrollTo()` is used where elements may be off-screen (CHECKOUT, CONTINUE buttons). If the app uses `NestedScrollView`, replace with a `NestedScrollViewExtension` action if scrolling fails.
5. **Credentials** — `standard_user` / `secret_sauce` are the publicly documented test credentials for the SauceLabs demo app.
6. **Single test flow** — one E2E test covers the complete happy-path checkout. Negative and edge-case tests are out of scope for this exercise.
7. **Execution environment** — tests are designed to run on a local emulator (API 26+) or a physical device. Cloud execution (e.g., Sauce Labs Real Device Cloud) is supported with no code changes.
