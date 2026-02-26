package com.saucelabs.sampleapp.utils

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until

object WaitUtils {

    private const val DEFAULT_TIMEOUT_MS = 5_000L

    fun waitForViewById(uiDevice: UiDevice, resourceId: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS) {
        uiDevice.wait(Until.findObject(By.res(resourceId)), timeoutMs)
    }

    fun waitForViewByText(uiDevice: UiDevice, text: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS) {
        uiDevice.wait(Until.findObject(By.text(text)), timeoutMs)
    }

    fun assertViewDisplayed(id: Int) {
        onView(withId(id)).check(matches(isDisplayed()))
    }
}
