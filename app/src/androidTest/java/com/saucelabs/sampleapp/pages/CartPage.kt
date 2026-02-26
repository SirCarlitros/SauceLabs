package com.saucelabs.sampleapp.pages

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

class CartPage : BasePage<CartPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val cartHeader      get() = onViewWithText("YOUR CART")
    private val checkoutButton  get() = onViewWithText("CHECKOUT")

    // ── Assertions ───────────────────────────────────────────────────────────

    override fun verify(): CartPage {
        cartHeader.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    fun proceedToCheckout() {
        checkoutButton.perform(scrollTo(), click())
    }
}
