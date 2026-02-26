package com.saucelabs.sampleapp.tests.regression

import com.saucelabs.sampleapp.base.BaseTest
import com.saucelabs.sampleapp.pages.CartPage
import com.saucelabs.sampleapp.pages.CheckoutOverviewPage
import com.saucelabs.sampleapp.pages.CheckoutPage
import com.saucelabs.sampleapp.pages.LoginPage
import com.saucelabs.sampleapp.pages.OrderConfirmationPage
import com.saucelabs.sampleapp.pages.Page
import com.saucelabs.sampleapp.pages.ProductDetailPage
import com.saucelabs.sampleapp.pages.ProductsPage
import com.saucelabs.sampleapp.utils.TestDataProvider
import org.junit.Test

/**
 * Regression suite: end-to-end checkout flow.
 *
 * Each [Page]<T>() call constructs a concrete page and auto-calls [BasePage.verify],
 * confirming the app navigated to the expected screen before any action is taken.
 * Navigation methods return Unit — the test owns the flow, not the pages.
 */
class CheckoutFlowTest : BaseTest() {

    @Test
    fun testEntireFlow() {
        // Load the recorded cassette — all responses are enqueued in order at once
        cassettePlayer.load("checkout_flow.json")

        // 1. Login
        Page<LoginPage>()
            .enterUsername(TestDataProvider.STANDARD_USER)
            .enterPassword(TestDataProvider.PASSWORD)
            .clickSignIn()

        // 2. Verify products page, open first item detail then go back
        Page<ProductsPage>()
            .selectFirstProduct()

        Page<ProductDetailPage>()   // verify() asserts "BACK TO PRODUCTS" is visible
            .goBack()

        // 3. Back on products — add first two items to cart, then open cart
        Page<ProductsPage>()
            .addToCartForItem(0)
            .addToCartForItem(1)
            .clickCartIcon()

        // 4. Cart — verify "YOUR CART", scroll to and tap CHECKOUT
        Page<CartPage>()
            .proceedToCheckout()

        // 5. Checkout form — fill details, scroll to and tap CONTINUE
        Page<CheckoutPage>()
            .enterFirstName(TestDataProvider.FIRST_NAME)
            .enterLastName(TestDataProvider.LAST_NAME)
            .enterZipCode(TestDataProvider.ZIP_CODE)
            .clickContinue()

        // 6. Order overview — tap FINISH
        Page<CheckoutOverviewPage>()
            .clickFinish()

        // 7. Confirmation — verify() already asserts "THANK YOU FOR YOUR ORDER"
        Page<OrderConfirmationPage>()
            .verifyThankYouMessageDisplayed()
    }
}

