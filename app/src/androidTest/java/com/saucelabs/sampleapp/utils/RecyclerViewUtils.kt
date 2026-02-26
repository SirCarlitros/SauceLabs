package com.saucelabs.sampleapp.utils

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import org.hamcrest.Matcher

object RecyclerViewUtils {

    /**
     * Returns a [ViewAction] that finds a child [TextView] with [text] inside
     * a RecyclerView item and clicks it. Use with [RecyclerViewActions.actionOnItemAtPosition].
     */
    fun clickChildWithText(text: String): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = isDisplayed()
        override fun getDescription() = "click child view with text '$text'"
        override fun perform(uiController: UiController, view: View) {
            findViewWithText(view, text)?.apply {
                performClick()
                uiController.loopMainThreadUntilIdle()
            }
        }
    }

    private fun findViewWithText(view: View, text: String): View? {
        if (view is TextView && view.text.toString() == text) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                findViewWithText(view.getChildAt(i), text)?.let { return it }
            }
        }
        return null
    }
}
