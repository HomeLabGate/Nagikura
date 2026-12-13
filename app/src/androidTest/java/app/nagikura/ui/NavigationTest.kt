// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import android.accessibilityservice.AccessibilityService
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import app.nagikura.design.NkPalettes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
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
        if (compose.onAllNodes(hasTestTag("tour_skip")).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithTag("tour_skip").performClick()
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
        compose.onNodeWithTag("more_body_categories").assertIsDisplayed()
        compose.onNodeWithTag("more_categories").performClick()
        compose.onNodeWithTag("more_body_categories").assertDoesNotExist()
        val page = compose.onNodeWithTag("more_overview")
        page.performScrollToNode(hasTestTag("more_themes"))
        compose.onNodeWithTag("more_themes").performClick()
        val lastTheme = "theme_${NkPalettes.all.last().id}"
        page.performScrollToNode(hasTestTag(lastTheme))
        compose.onNodeWithTag(lastTheme).assertIsDisplayed()
        page.performScrollToNode(hasTestTag("more_about"))
        compose.onNodeWithTag("more_about").performClick()
        page.performScrollToNode(hasTestTag("more_body_about"))
        compose.onNodeWithTag("more_body_about").assertIsDisplayed()
        page.performScrollToNode(hasTestTag("more_themes"))
        compose.onNodeWithTag("more_themes").performClick()
        compose.onNodeWithTag(lastTheme).assertDoesNotExist()
        page.performScrollToNode(hasTestTag("more_accounts"))
        compose.onNodeWithTag("more_accounts").performClick()
        compose.onNodeWithTag("add_account").assertIsDisplayed()
        compose.onNodeWithTag("dock_home").performClick()
        compose.onNodeWithTag("home_accounts").performClick()
        compose.onNodeWithTag("add_account").assertIsDisplayed()
        compose.onNodeWithTag("dock_transactions").performClick()
        compose.onNodeWithTag("activity_filters").assertIsDisplayed()
    }

    @Test
    fun tourCanAdvanceSkipAndReplay() {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("app_header")).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodes(hasTestTag("tour_skip")).fetchSemanticsNodes().isEmpty()) {
            compose.onNodeWithTag("dock_more").performClick()
            val page = compose.onNodeWithTag("more_overview")
            page.performScrollToNode(hasTestTag("more_about"))
            compose.onNodeWithTag("more_about").performClick()
            page.performScrollToNode(hasTestTag("github_updates"))
            compose.onNodeWithTag("github_updates").assertIsDisplayed()
            page.performScrollToNode(hasTestTag("replay_tour"))
            compose.onNodeWithTag("replay_tour").performClick()
        }
        compose.onNodeWithTag("guide_tour").assertIsDisplayed()
        compose.onNodeWithTag("tour_next").performClick()
        compose.onNodeWithTag("dock_transactions").assertIsSelected()
        compose.onNodeWithTag("tour_next").performClick()
        compose.onNodeWithTag("dock_plan").assertIsSelected()
        compose.onNodeWithTag("tour_skip").performClick()
        compose.onNodeWithTag("guide_tour").assertDoesNotExist()
        compose.onNodeWithTag("glass_dock").assertIsDisplayed()
    }

    @Test
    fun smsPermissionCanBeCancelledWithoutEnablingBankWatch() {
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("app_header")).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodes(hasTestTag("tour_skip")).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithTag("tour_skip").performClick()
        }
        compose.onNodeWithTag("dock_more").performClick()
        val page = compose.onNodeWithTag("more_overview")
        page.performScrollToNode(hasTestTag("more_sms"))
        compose.onNodeWithTag("more_sms").performClick()
        page.performScrollToNode(hasTestTag("watch_bank_sms"))
        val watch = compose.onNodeWithTag("watch_bank_sms").assertIsOff()
        compose.onNodeWithTag("bank_sms_alerts").assertIsNotEnabled()
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        watch.performClick()
        compose.waitUntil(5_000) {
            automation.rootInActiveWindow?.packageName?.toString()
                ?.endsWith(".permissioncontroller") == true
        }
        assertTrue(automation.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK))
        watch.assertIsOff()
        compose.onNodeWithTag("bank_sms_alerts").assertIsNotEnabled()
        compose.onNodeWithTag("dock_home").performClick().assertIsSelected()
    }

    private fun assertMenuFits(tag: String) {
        val anchor = compose.onNodeWithTag(tag)
        val expectedWidth = anchor.fetchSemanticsNode().boundsInRoot.width
        anchor.performClick()
        val menu = compose.onNodeWithTag("${tag}_popup").assertIsDisplayed()
        assertEquals(expectedWidth, menu.fetchSemanticsNode().boundsInRoot.width, 1f)
    }
}
