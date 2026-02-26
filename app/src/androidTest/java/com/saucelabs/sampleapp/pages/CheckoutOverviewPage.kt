package com.saucelabs.sampleapp.pages

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

/**
 * Page object for the Checkout Overview (order summary) screen.
 */
class CheckoutOverviewPage : BasePage<CheckoutOverviewPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val finishButton get() = onViewWithText("FINISH")
    private val cancelButton get() = onViewWithText("CANCEL")

    override fun verify(): CheckoutOverviewPage {
        finishButton.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    fun clickFinish() {
        finishButton.perform(click())
    }

    fun clickCancel() {
        cancelButton.perform(click())
    }
}
