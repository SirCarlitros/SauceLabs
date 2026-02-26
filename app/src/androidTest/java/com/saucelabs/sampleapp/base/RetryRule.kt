package com.saucelabs.sampleapp.base

import android.util.Log
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * JUnit [TestRule] that re-runs a failed test up to [maxAttempts] times before
 * propagating the failure. Applied automatically in [BaseTest].
 *
 * The retry count is also configurable at runtime via an instrumentation argument,
 * useful for CI where the value may differ between environments:
 *
 *   adb shell am instrument ... -e retry_count 3
 */
class RetryRule(private val maxAttempts: Int = 2) : TestRule {

    override fun apply(base: Statement, description: Description): Statement =
        object : Statement() {
            override fun evaluate() {
                var caught: Throwable? = null
                for (attempt in 1..maxAttempts) {
                    try {
                        base.evaluate()
                        return  // passed — stop retrying
                    } catch (t: Throwable) {
                        caught = t
                        Log.w(TAG, "Attempt $attempt/$maxAttempts failed: [${description.methodName}] — ${t.message}")
                    }
                }
                throw caught!!
            }
        }

    companion object {
        private const val TAG = "RetryRule"
    }
}
