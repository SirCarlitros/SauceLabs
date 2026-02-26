package com.saucelabs.sampleapp.utils

/**
 * Centralizes test data and configuration to avoid hard-coded values in tests.
 * Update credentials/values to match the actual APK under test.
 */
object TestDataProvider {

    // --- Credentials (update to match actual APK) ---
    const val STANDARD_USER = "standard_user"
    const val LOCKED_OUT_USER = "locked_out_user"
    const val PASSWORD = "secret_sauce"

    // --- Checkout form data ---
    const val FIRST_NAME = "John"
    const val LAST_NAME  = "Doe"
    const val ZIP_CODE   = "10001"

    // --- Timeouts ---
    const val SHORT_WAIT_MS = 2_000L
    const val MEDIUM_WAIT_MS = 5_000L
    const val LONG_WAIT_MS = 10_000L

    // --- App package ---
    const val APP_PACKAGE = "com.saucelabs.sampleapp"
}
