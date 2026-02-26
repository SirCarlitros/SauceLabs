package com.saucelabs.sampleapp.pages

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText

/**
 * Generic base for all page objects.
 *
 * The type parameter [T] is the concrete page itself, enabling fluent chaining:
 *
 *   LoginPage()
 *     .enterUsername("user")   // returns LoginPage
 *     .enterPassword("pass")   // returns LoginPage
 *     .clickSignIn()           // returns ProductsPage
 *
 * Every concrete page must implement [self] to return `this`:
 *
 *   class LoginPage : BasePage<LoginPage>() {
 *       override fun self() = this
 *   }
 */
abstract class BasePage<T : BasePage<T>> {

    /** Called automatically on every page construction to assert the page is visible. */
    abstract fun verify(): T

    init {
        @Suppress("LeakingThis")
        verify()
    }

    /** Returns the concrete page instance for fluent method chaining. */
    protected abstract fun self(): T

    // ── Protected Espresso helpers ───────────────────────────────────────────

    protected fun onViewWithId(id: Int): ViewInteraction =
        onView(withId(id))

    protected fun onViewWithText(text: String): ViewInteraction =
        onView(withText(text))

    protected fun onViewWithHint(hint: String): ViewInteraction =
        onView(withHint(hint))

    protected fun onViewWithContentDesc(desc: String): ViewInteraction =
        onView(withContentDescription(desc))
}

/**
 * Factory that creates and returns a concrete page, automatically triggering [BasePage.verify].
 *
 * Use this in tests to declare every page transition explicitly:
 *
 *   Page<LoginPage>()
 *       .enterUsername("user")
 *       .enterPassword("pass")
 *       .clickSignIn()          // action only – returns Unit
 *
 *   Page<ProductsPage>()        // construction triggers verify(), confirming navigation succeeded
 *       .selectFirstProduct()
 */
inline fun <reified T : BasePage<T>> Page(): T =
    T::class.java.getDeclaredConstructor().newInstance()
