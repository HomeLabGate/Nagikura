// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.nagikura.R
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkGlassDialogSurface
import app.nagikura.design.NkListRow
import app.nagikura.design.NkTextField
import app.nagikura.finance.CurrencyCatalog
import app.nagikura.finance.Money
import java.util.Currency
import java.util.Locale

@Composable
internal fun CurrencyPicker(
    env: UiEnv,
    glassMode: GlassMode,
    selected: String,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val tokens = LocalNkTokens.current
    if (enabled) {
        NkButton(
            text = stringResource(R.string.currency_choose, selected),
            onClick = { open = true },
            primary = false,
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        Text(
            stringResource(R.string.currency_fixed, selected),
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    if (!open || !enabled) return

    var query by rememberSaveable { mutableStateOf("") }
    var custom by rememberSaveable { mutableStateOf(false) }
    val toman = stringResource(R.string.currency_toman)
    val locale = if (env.language.usesPersian(env.systemLocales)) Locale.forLanguageTag("fa")
    else Locale.ENGLISH
    val all = remember(env.knownCurrencies, selected, locale, toman) {
        CurrencyCatalog.codes(env.knownCurrencies + selected).map { code ->
            code to if (code == "IRT") toman else runCatching {
                Currency.getInstance(code).getDisplayName(locale)
            }.getOrNull()?.takeUnless { it == code }
        }
    }
    val results = remember(all, query) {
        val search = query.trim()
        all.filter { (code, name) ->
            code.contains(search, ignoreCase = true) || name?.contains(search, ignoreCase = true) == true
        }
    }
    val code = query.trim().uppercase(Locale.ROOT)
    fun choose(value: String) {
        onSelect(value)
        open = false
    }
    Dialog(onDismissRequest = { open = false }) {
        NkGlassDialogSurface(glassMode, Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(CurrencyPickerSpacing.gap)) {
                Text(
                    stringResource(if (custom) R.string.currency_custom else R.string.currency),
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.textPrimary,
                )
                NkTextField(
                    query,
                    { query = it },
                    stringResource(if (custom) R.string.currency_custom_hint
                    else R.string.currency_search),
                )
                if (custom) {
                    NkButton(
                        text = stringResource(R.string.currency_use_code),
                        onClick = { choose(code) },
                        enabled = Money.isValidCurrency(query.trim()),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.42f).dp
                    LazyColumn(modifier = Modifier.heightIn(max = maxHeight)) {
                        items(results, key = { it.first }) { (id, name) ->
                            NkListRow(
                                title = id,
                                subtitle = name,
                                trailing = if (selected == id) {
                                    stringResource(R.string.currency_selected)
                                } else null,
                                onClick = { choose(id) },
                            )
                        }
                    }
                    if (results.isEmpty()) {
                        Text(stringResource(R.string.currency_no_results), color = tokens.textMuted)
                    }
                    NkButton(
                        stringResource(R.string.currency_custom),
                        onClick = { custom = true },
                        primary = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                NkButton(
                    text = stringResource(R.string.cancel),
                    onClick = { open = false },
                    primary = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private object CurrencyPickerSpacing {
    val gap = 8.dp
}
