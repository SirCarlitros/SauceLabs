package com.saucelabs.sampleapp.pages

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

/**
 * Page object for the Login screen.
 *
 * Usage example (using [Page] factory):
 *
 *   Page<LoginPage>()
 *       .enterUsername(TestDataProvider.STANDARD_USER)
 *       .enterPassword(TestDataProvider.PASSWORD)
 *       .clickSignIn()
 *
 *   Page<ProductsPage>()   // verify() confirms navigation succeeded
 *       ...
 */
class LoginPage : BasePage<LoginPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val usernameField get() = onViewWithHint("Username")
    private val passwordField get() = onViewWithHint("Password")
    private val loginButton   get() = onViewWithText("Login")
    private val errorMessage  get() = onViewWithContentDesc("test-Error message")

    // ── Assertions ───────────────────────────────────────────────────────────

    override fun verify(): LoginPage {
        loginButton.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    fun enterUsername(username: String): LoginPage {
        usernameField.perform(replaceText(username), closeSoftKeyboard())
        return self()
    }

    fun enterPassword(password: String): LoginPage {
        passwordField.perform(replaceText(password), closeSoftKeyboard())
        return self()
    }

    /** Taps the Login button. Use [Page]<ProductsPage>() after a successful login. */
    fun clickSignIn() {
        loginButton.perform(click())
    }
}
