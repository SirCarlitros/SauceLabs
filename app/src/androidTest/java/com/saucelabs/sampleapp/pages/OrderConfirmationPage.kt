package com.saucelabs.sampleapp.pages

import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

class OrderConfirmationPage : BasePage<OrderConfirmationPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val thankYouMessage get() = onViewWithText("THANK YOU FOR YOUR ORDER")

    // ── Assertions ───────────────────────────────────────────────────────────

    override fun verify(): OrderConfirmationPage {
        thankYouMessage.check(matches(isDisplayed()))
        return self()
    }

    fun verifyThankYouMessageDisplayed(): OrderConfirmationPage {
        return verify()
    }
}
