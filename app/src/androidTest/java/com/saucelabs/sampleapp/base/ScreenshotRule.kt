package com.saucelabs.sampleapp.base

import android.os.Environment
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * JUnit [TestWatcher] that takes a screenshot whenever a test fails and saves it to
 * `<external-storage>/test-screenshots/<TestClass>/<methodName>_<timestamp>.png`.
 *
 * Screenshots are retrievable from the device via:
 *   adb pull /sdcard/test-screenshots ./screenshots
 *
 * In CI pipelines, add this pull command as a post-step so artefacts are always
 * collected even when the build fails.
 */
class ScreenshotRule : TestWatcher() {

    override fun failed(e: Throwable, description: Description) {
        takeScreenshot(
            className  = description.className.substringAfterLast('.'),
            methodName = description.methodName
        )
    }

    private fun takeScreenshot(className: String, methodName: String) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val dir = File(
                Environment.getExternalStorageDirectory(),
                "test-screenshots/$className"
            ).also { it.mkdirs() }

            val file = File(dir, "${methodName}_$timestamp.png")

            UiDevice
                .getInstance(InstrumentationRegistry.getInstrumentation())
                .takeScreenshot(file)

            Log.i(TAG, "Screenshot saved: ${file.absolutePath}")
        } catch (ex: Exception) {
            Log.e(TAG, "Failed to take screenshot: ${ex.message}")
        }
    }

    companion object {
        private const val TAG = "ScreenshotRule"
    }
}
