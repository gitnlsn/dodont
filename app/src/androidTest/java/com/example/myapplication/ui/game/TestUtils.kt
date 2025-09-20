package com.example.myapplication.ui.game

import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.platform.app.InstrumentationRegistry
import org.hamcrest.Matcher
import org.hamcrest.Matchers
import java.lang.StringBuilder

object TestUtils {
    private const val TAG = "GameFragmentTest"

    /**
     * Logs detailed information about a view
     */
    fun logViewDetails(viewId: Int, description: String) {
        Espresso.onView(ViewMatchers.withId(viewId)).perform(object : ViewAction {
            override fun getDescription(): String = "Log view details: $description"

            override fun getConstraints(): Matcher<View> = Matchers.any(View::class.java)

            override fun perform(uiController: UiController, view: View) {
                val info = StringBuilder()
                info.append("\n========== VIEW DEBUG INFO: $description ==========\n")
                info.append("View ID: ${view.id}\n")
                info.append("View Class: ${view.javaClass.simpleName}\n")
                info.append("Is Enabled: ${view.isEnabled}\n")
                info.append("Is Clickable: ${view.isClickable}\n")
                info.append("Is Focusable: ${view.isFocusable}\n")
                info.append("Is Visible: ${view.visibility == View.VISIBLE}\n")
                info.append("Alpha: ${view.alpha}\n")
                info.append("Location on Screen: [${getLocationOnScreen(view)}]\n")
                info.append("Width: ${view.width}, Height: ${view.height}\n")
                info.append("Left: ${view.left}, Top: ${view.top}, Right: ${view.right}, Bottom: ${view.bottom}\n")

                // Check if view is covered by another view
                val parent = view.parent as? ViewGroup
                if (parent != null) {
                    info.append("Parent: ${parent.javaClass.simpleName}\n")
                    info.append("Siblings count: ${parent.childCount}\n")
                    val index = parent.indexOfChild(view)
                    info.append("Child index: $index\n")

                    // Check for overlapping siblings
                    for (i in index + 1 until parent.childCount) {
                        val sibling = parent.getChildAt(i)
                        if (sibling.visibility == View.VISIBLE && viewsOverlap(view, sibling)) {
                            info.append("WARNING: Potentially covered by sibling: ${sibling.javaClass.simpleName} (id: ${sibling.id})\n")
                        }
                    }
                }

                // Check touch delegate
                if (view.touchDelegate != null) {
                    info.append("Has TouchDelegate: true\n")
                }

                // Check if in scrollable container
                var scrollableParent = findScrollableParent(view)
                if (scrollableParent != null) {
                    info.append("Inside scrollable: ${scrollableParent.javaClass.simpleName}\n")
                }

                info.append("================================================\n")

                Log.d(TAG, info.toString())

                // Also send to instrumentation output
                val bundle = android.os.Bundle()
                bundle.putString("view_debug", info.toString())
                InstrumentationRegistry.getInstrumentation().sendStatus(0, bundle)
            }
        })
    }

    /**
     * Performs a click with detailed logging and retry
     */
    fun clickWithLogging(viewId: Int, description: String): ViewAction {
        return object : ViewAction {
            override fun getDescription(): String = "Click with logging: $description"

            override fun getConstraints(): Matcher<View> = Matchers.allOf(
                ViewMatchers.isDisplayed(),
                ViewMatchers.isEnabled()
            )

            override fun perform(uiController: UiController, view: View) {
                Log.d(TAG, "Attempting to click: $description")
                Log.d(TAG, "View state before click - Enabled: ${view.isEnabled}, Clickable: ${view.isClickable}")

                val location = getLocationOnScreen(view)
                Log.d(TAG, "Click coordinates: $location")

                try {
                    // Try standard click first
                    ViewActions.click().perform(uiController, view)
                    Log.d(TAG, "Click successful: $description")
                } catch (e: Exception) {
                    Log.e(TAG, "Click failed: $description", e)

                    // Log more details on failure
                    logViewHierarchy(view)

                    // Try alternative click method
                    try {
                        Log.d(TAG, "Trying alternative click method...")
                        view.performClick()
                        Log.d(TAG, "Alternative click successful")
                    } catch (e2: Exception) {
                        Log.e(TAG, "Alternative click also failed", e2)
                        throw e // Re-throw original exception
                    }
                }
            }
        }
    }

    /**
     * Waits for a condition with logging
     */
    fun waitForCondition(
        description: String,
        timeoutMs: Long = 5000,
        checkIntervalMs: Long = 100,
        condition: () -> Boolean
    ): Boolean {
        Log.d(TAG, "Waiting for: $description (timeout: ${timeoutMs}ms)")
        val startTime = System.currentTimeMillis()
        var elapsed = 0L

        while (elapsed < timeoutMs) {
            if (condition()) {
                Log.d(TAG, "Condition met: $description (after ${elapsed}ms)")
                return true
            }

            Thread.sleep(checkIntervalMs)
            elapsed = System.currentTimeMillis() - startTime

            // Log progress every second
            if (elapsed % 1000 < checkIntervalMs) {
                Log.d(TAG, "Still waiting for: $description (${elapsed}ms elapsed)")
            }
        }

        Log.e(TAG, "Timeout waiting for: $description (after ${timeoutMs}ms)")
        return false
    }

    /**
     * Custom assertion that logs on failure
     */
    fun assertWithLogging(description: String, assertion: ViewAssertion): ViewAssertion {
        return ViewAssertion { view, noViewFoundException ->
            try {
                Log.d(TAG, "Checking assertion: $description")
                assertion.check(view, noViewFoundException)
                Log.d(TAG, "Assertion passed: $description")
            } catch (e: AssertionError) {
                Log.e(TAG, "Assertion failed: $description")
                if (view != null) {
                    logViewDetails(view)
                    logViewHierarchy(view)
                }
                throw e
            }
        }
    }

    private fun getLocationOnScreen(view: View): String {
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        return "[${location[0]}, ${location[1]}]"
    }

    private fun viewsOverlap(view1: View, view2: View): Boolean {
        val loc1 = IntArray(2)
        val loc2 = IntArray(2)
        view1.getLocationOnScreen(loc1)
        view2.getLocationOnScreen(loc2)

        val rect1 = android.graphics.Rect(loc1[0], loc1[1],
            loc1[0] + view1.width, loc1[1] + view1.height)
        val rect2 = android.graphics.Rect(loc2[0], loc2[1],
            loc2[0] + view2.width, loc2[1] + view2.height)

        return rect1.intersect(rect2)
    }

    private fun findScrollableParent(view: View): ViewGroup? {
        var parent = view.parent
        while (parent != null && parent is ViewGroup) {
            if (parent.isScrollContainer ||
                parent is android.widget.ScrollView ||
                parent is androidx.core.widget.NestedScrollView ||
                parent is androidx.recyclerview.widget.RecyclerView) {
                return parent
            }
            parent = parent.parent
        }
        return null
    }

    private fun logViewDetails(view: View) {
        val info = StringBuilder()
        info.append("View: ${view.javaClass.simpleName}, ")
        info.append("ID: ${view.id}, ")
        info.append("Enabled: ${view.isEnabled}, ")
        info.append("Visible: ${view.visibility == View.VISIBLE}, ")
        info.append("Dimensions: ${view.width}x${view.height}")
        Log.d(TAG, info.toString())
    }

    private fun logViewHierarchy(view: View, depth: Int = 0) {
        if (depth == 0) {
            Log.d(TAG, "=== VIEW HIERARCHY ===")
        }

        val indent = "  ".repeat(depth)
        val info = StringBuilder()
        info.append(indent)
        info.append("${view.javaClass.simpleName} ")
        info.append("[id:${view.id}, ")
        info.append("enabled:${view.isEnabled}, ")
        info.append("visible:${view.visibility == View.VISIBLE}, ")
        info.append("clickable:${view.isClickable}]")

        Log.d(TAG, info.toString())

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                logViewHierarchy(view.getChildAt(i), depth + 1)
            }
        }

        if (depth == 0) {
            Log.d(TAG, "=== END HIERARCHY ===")
        }
    }

    /**
     * Performs an action and logs the result
     */
    fun performWithLogging(interaction: ViewInteraction, action: ViewAction, description: String) {
        try {
            Log.d(TAG, "Performing: $description")
            interaction.perform(action)
            Log.d(TAG, "Success: $description")
        } catch (e: Exception) {
            Log.e(TAG, "Failed: $description", e)
            throw e
        }
    }
}