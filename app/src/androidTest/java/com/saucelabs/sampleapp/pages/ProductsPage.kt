package com.saucelabs.sampleapp.pages

import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import com.saucelabs.sampleapp.utils.RecyclerViewUtils
import org.hamcrest.Matchers.allOf

class ProductsPage : BasePage<ProductsPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val productList get() = onViewWithText("PRODUCTS")
    private val recyclerView get() = onView(allOf(isAssignableFrom(RecyclerView::class.java), isDisplayed()))
    private val cartIcon    get() = onViewWithContentDesc("cart")

    // ── Assertions ───────────────────────────────────────────────────────────

    override fun verify(): ProductsPage {
        productList.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    /** Taps the item row at [position] — navigates to [ProductDetailPage]. */
    fun selectFirstProduct() {
        recyclerView.perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, click())
        )
    }

    /** Clicks the "ADD TO CART" button inside the item at [position]. Stays on this page. */
    fun addToCartForItem(position: Int): ProductsPage {
        recyclerView.perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                position,
                RecyclerViewUtils.clickChildWithText("ADD TO CART")
            )
        )
        return self()
    }

    /** Taps the cart icon to navigate to the Cart screen. */
    fun clickCartIcon() {
        cartIcon.perform(click())
    }
}
