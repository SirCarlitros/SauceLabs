package com.saucelabs.sampleapp.pages

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed

class CheckoutPage : BasePage<CheckoutPage>() {

    override fun self() = this

    // ── Locators ─────────────────────────────────────────────────────────────

    private val firstNameField get() = onViewWithHint("First Name")
    private val lastNameField  get() = onViewWithHint("Last Name")
    private val zipCodeField   get() = onViewWithHint("Zip/Postal Code")
    private val continueButton get() = onViewWithText("CONTINUE")

    // ── Assertions ───────────────────────────────────────────────────────────

    override fun verify(): CheckoutPage {
        firstNameField.check(matches(isDisplayed()))
        return self()
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    fun enterFirstName(firstName: String): CheckoutPage {
        firstNameField.perform(scrollTo(), replaceText(firstName), closeSoftKeyboard())
        return self()
    }

    fun enterLastName(lastName: String): CheckoutPage {
        lastNameField.perform(scrollTo(), replaceText(lastName), closeSoftKeyboard())
        return self()
    }

    fun enterZipCode(zip: String): CheckoutPage {
        zipCodeField.perform(scrollTo(), replaceText(zip), closeSoftKeyboard())
        return self()
    }

    fun clickContinue() {
        continueButton.perform(scrollTo(), click())
    }
}
