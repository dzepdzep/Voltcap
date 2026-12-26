package com.shelf.launcher.ui

import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 838 (D688): the phone remote drives the window that is open, not the home behind it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-mdpi")
class RemoteKeys838RoboTest {
    private val rule = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(rule)

    private fun press(k: String) {
        rule.runOnUiThread { RemoteKeys.press(rule.activity.window.decorView, k) }
        rule.waitForIdle()
    }

    @org.junit.After fun leave() { RemoteKeys.hasController = { it.hasWindowFocus() } }

    @Test fun theOpenWindowTakesTheButtons() {
        var open by mutableStateOf(true)
        val pressed = ArrayList<String>()
        rule.setContent {
            Text("home")
            if (open) ShelfDialog(Icons.Filled.Info, "A window", onDismiss = { open = false }) {
                Column { listOf("One", "Two", "Three").forEach { n -> MenuRow(Icons.Filled.Info, n, focusFirst = n == "One") { pressed += n } } }
            }
        }
        rule.waitForIdle()
        val home: View = rule.activity.window.decorView
        RemoteKeys.hasController = { v -> android.view.inspector.WindowInspector.getGlobalWindowViews().let { all -> v === (all.lastOrNull { it !== home } ?: home) } }
        assertFalse("the window has the controller", RemoteKeys.target(home) === home)
        press("A"); press("DOWN"); press("A")
        assertEquals(listOf("One", "Two"), pressed)
        press("B")
        assertFalse("B closes the window", open)
    }
}
