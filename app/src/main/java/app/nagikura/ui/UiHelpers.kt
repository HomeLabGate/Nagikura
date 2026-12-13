// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.nagikura.R
import app.nagikura.data.local.CategoryEntity
import app.nagikura.date.AppCalendar
import app.nagikura.date.NagikuraDates
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkChip
import app.nagikura.design.NkGlassDialogSurface
import app.nagikura.design.GlassMode
import app.nagikura.finance.Money
import app.nagikura.language.AppLanguage
import java.time.LocalDate
import java.util.Currency
import java.util.Locale

/** Language/calendar context every screen formats through. No hand-built date strings. */
data class UiEnv(
    val language: AppLanguage,
    val calendar: AppCalendar,
    val systemLocales: List<Locale>,
    val knownCurrencies: Set<String> = emptySet(),
    val preferredCurrency: String? = null,
) {
    fun defaultCurrency(): String = preferredCurrency ?: systemLocales.firstNotNullOfOrNull {
        runCatching { Currency.getInstance(it)?.currencyCode }.getOrNull()
            ?.takeIf(Money::isValidCurrency)
    } ?: if (language.usesPersian(systemLocales)) "IRR" else "USD"

    fun money(minor: Long, currency: String, signed: Boolean = false): String =
        Money.format(minor, currency, language, systemLocales, signed)

    fun date(date: LocalDate): String =
        NagikuraDates.format(date, calendar, language, systemLocales)

    fun dateNumeric(date: LocalDate): String =
        NagikuraDates.formatNumeric(date, calendar, language, systemLocales)

    fun digits(text: String): String = language.localizeDigits(text, systemLocales)

    fun parseDate(text: String): LocalDate? = NagikuraDates.parseOrNull(text, calendar)
}

@Composable
fun categoryDisplayName(category: CategoryEntity): String = when (category.nameKey) {
    "cat_salary" -> stringResource(R.string.cat_salary)
    "cat_other_income" -> stringResource(R.string.cat_other_income)
    "cat_food" -> stringResource(R.string.cat_food)
    "cat_transport" -> stringResource(R.string.cat_transport)
    "cat_housing" -> stringResource(R.string.cat_housing)
    "cat_bills" -> stringResource(R.string.cat_bills)
    "cat_health" -> stringResource(R.string.cat_health)
    "cat_shopping" -> stringResource(R.string.cat_shopping)
    "cat_entertainment" -> stringResource(R.string.cat_entertainment)
    "cat_education" -> stringResource(R.string.cat_education)
    "cat_other_expense" -> stringResource(R.string.cat_other_expense)
    else -> category.name
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipSelector(
    options: List<Pair<String, String>>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (id, label) ->
            NkChip(text = label, selected = id == selectedId, onClick = { onSelect(id) })
        }
    }
}

@Composable
fun FormDialog(
    title: String,
    glassMode: GlassMode,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    errorText: String? = null,
    content: @Composable () -> Unit,
) {
    val tokens = LocalNkTokens.current
    Dialog(onDismissRequest = onDismiss) {
        NkGlassDialogSurface(
            mode = glassMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .testTag("form_dialog"),
        ) {
            Text(text = title, color = tokens.textPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                content()
                if (errorText != null) {
                    Text(text = errorText, color = tokens.danger)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NkButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                    primary = false,
                    modifier = Modifier.weight(1f),
                )
                NkButton(
                    text = stringResource(R.string.save),
                    onClick = onSave,
                    enabled = saveEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "form_save",
                )
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    text: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = {
            NkButton(text = stringResource(R.string.confirm), onClick = onConfirm)
        },
        dismissButton = {
            NkButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
                primary = false,
            )
        },
    )
}

@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}
