// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.LayoutDirection
import app.nagikura.data.local.TransactionEntity
import app.nagikura.date.AppCalendar
import app.nagikura.design.NkPalettes
import app.nagikura.design.NkTheme
import app.nagikura.finance.FinanceState
import app.nagikura.language.AppLanguage
import app.nagikura.settings.Appearance
import java.time.LocalDate
import java.util.Locale
import org.junit.Rule
import org.junit.Test

class ReportsTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 13)

    @Test
    fun reportUsesSelectedCurrencyAndMonth() {
        show(AppLanguage.ENGLISH, AppCalendar.GREGORIAN, LayoutDirection.Ltr)
        assertNet(750, "IRR", AppLanguage.ENGLISH)
        compose.onNodeWithTag("report_month_2026_11").performScrollTo().performClick()
        compose.onNodeWithTag("report_month_selected").assertTextEquals("November 2026")
        compose.onNodeWithTag("report_categories").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("report_accounts").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("section_menu").performScrollTo().performClick()
        compose.onNodeWithTag("section_option_USD").performClick()
        assertNet(900, "USD", AppLanguage.ENGLISH)
        compose.onNodeWithTag("report_from").performScrollTo().performTextReplacement("bad")
        compose.onNodeWithTag("report_summary").assertDoesNotExist()
    }

    @Test
    fun persianChartGroupsByJalaliMonthAndUsesPersianDigitsInRtl() {
        show(AppLanguage.PERSIAN, AppCalendar.JALALI, LayoutDirection.Rtl)
        assertNet(750, "IRR", AppLanguage.PERSIAN)
        compose.onNodeWithTag("report_month_1405_9").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("report_month_selected").assertTextEquals("آذر ۱۴۰۵")
    }

    private fun assertNet(value: Long, currency: String, language: AppLanguage) {
        val env = UiEnv(language, AppCalendar.GREGORIAN, listOf(Locale.ENGLISH))
        compose.onNodeWithTag("report_net")
            .performScrollTo().assertTextEquals(env.money(value, currency, signed = true))
    }

    private fun show(language: AppLanguage, calendar: AppCalendar, direction: LayoutDirection) {
        val state = FinanceState(transactions = listOf(
            tx(1, "INCOME", 1_000, "IRR", today),
            tx(2, "EXPENSE", 250, "IRR", LocalDate.of(2026, 11, 25)),
            tx(3, "INCOME", 900, "USD", today),
            tx(4, "TRANSFER", 500, "IRR", today),
        ))
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                NkTheme(NkPalettes.default, Appearance.OLED_DARK) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        val env = UiEnv(language, calendar, listOf(Locale.ENGLISH))
                        ReportsSection(env, state, today)
                    }
                }
            }
        }
    }

    private fun tx(id: Long, type: String, amount: Long, currency: String, date: LocalDate) =
        TransactionEntity(
            id = id,
            type = type,
            amountMinor = amount,
            currency = currency,
            accountId = 1L,
            dateEpochDay = date.toEpochDay(),
        )
}
