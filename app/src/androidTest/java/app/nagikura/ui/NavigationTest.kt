// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.nagikura.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun chromeClearsSystemBarsAndSectionsAreReachable() {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("app_header"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        val header = compose.onNodeWithTag("app_header").fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("glass_dock").fetchSemanticsNode().boundsInRoot
        compose.runOnIdle {
            val decor = compose.activity.window.decorView
            val insets = requireNotNull(ViewCompat.getRootWindowInsets(decor))
                .getInsets(WindowInsetsCompat.Type.systemBars())
            assertTrue(header.top >= insets.top)
            assertTrue(dock.bottom <= decor.height - insets.bottom)
        }
        compose.onNodeWithTag("dock_reports").performClick().assertIsSelected()
        compose.onNodeWithTag("dock_plan").performClick()
        assertMenuFits("section_menu")
        compose.onNodeWithTag("section_option_goals").performClick()
        compose.onNodeWithTag("dock_more").performClick()
        compose.onNodeWithTag("more_overview").assertIsDisplayed()
        compose.onNodeWithTag("more_categories").performClick()
        assertMenuFits("more_section_menu")
        compose.onNodeWithTag("section_option_overview").performClick()
        compose.onNodeWithTag("more_accounts").performClick()
        compose.onNodeWithTag("add_account").assertIsDisplayed()
        compose.onNodeWithTag("dock_home").performClick()
        compose.onNodeWithTag("home_accounts").performClick()
        compose.onNodeWithTag("add_account").assertIsDisplayed()
        compose.onNodeWithTag("dock_transactions").performClick()
        compose.onNodeWithTag("activity_filters").assertIsDisplayed()
    }

    private fun assertMenuFits(tag: String) {
        val anchor = compose.onNodeWithTag(tag)
        val expectedWidth = anchor.fetchSemanticsNode().boundsInRoot.width
        anchor.performClick()
        val menu = compose.onNodeWithTag("${tag}_popup").assertIsDisplayed()
        assertEquals(expectedWidth, menu.fetchSemanticsNode().boundsInRoot.width, 1f)
    }
}
