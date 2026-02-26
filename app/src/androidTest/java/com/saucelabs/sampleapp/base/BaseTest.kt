package com.saucelabs.sampleapp.base

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.saucelabs.sampleapp.mock.CassettePlayer
import com.saucelabs.sampleapp.mock.MockServerManager
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
abstract class BaseTest {

    // ── Rules ─────────────────────────────────────────────────────────────────
    // ScreenshotRule wraps RetryRule so a screenshot is captured after all
    // retry attempts are exhausted and the test is truly marked as failed.

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(ScreenshotRule())
        .around(RetryRule(maxAttempts = 2))

    // ── Test infrastructure ───────────────────────────────────────────────────

    protected lateinit var uiDevice: UiDevice

    protected val mockServer = MockServerManager()

    /** Convenience player — call [CassettePlayer.load] before the first [Page] step. */
    protected val cassettePlayer by lazy { CassettePlayer(mockServer) }

    protected val targetContext
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    open fun setUp() {
        mockServer.start()
        uiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        launchApp()
        uiDevice.waitForIdle()
    }

    @After
    open fun tearDown() {
        mockServer.shutdown()
    }

    private fun launchApp() {
        val intent = targetContext.packageManager
            .getLaunchIntentForPackage(targetContext.packageName)
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK) }
        targetContext.startActivity(intent)
    }
}
