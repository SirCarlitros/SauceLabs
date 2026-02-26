package com.saucelabs.sampleapp.pages

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

class ProductDetailPage : BasePage<ProductDetailPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val backButton   get() = onViewWithText("BACK TO PRODUCTS")
    private val addToCartButton get() = onViewWithText("ADD TO CART")

    // ── Assertions ───────────────────────────────────────────────────────────

    /** Confirms we are on the detail screen by asserting the back label is visible. */
    override fun verify(): ProductDetailPage {
        backButton.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    fun addToCart(): ProductDetailPage {
        addToCartButton.perform(click())
        return self()
    }

    /** Clicks "BACK TO PRODUCTS" — navigates back to [ProductsPage]. */
    fun goBack() {
        backButton.perform(click())
    }
}
