// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.nagikura.R
import app.nagikura.backup.BackupCrypto
import app.nagikura.backup.BackupData
import app.nagikura.backup.CsvExport
import app.nagikura.data.local.SmsDraftEntity
import app.nagikura.date.AppCalendar
import app.nagikura.design.AppearancePicker
import app.nagikura.design.DesignGallery
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSpacing
import app.nagikura.design.NkSectionMenu
import app.nagikura.design.NkRouteFade
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.design.ReducedTransparencyRow
import app.nagikura.design.ThemePicker
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageScreen
import app.nagikura.lock.PinHasher
import app.nagikura.settings.AppSettings
import app.nagikura.sms.SmsImport
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MoreScreen(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    selectedCalendar: AppCalendar,
    onCalendarSelected: (AppCalendar) -> Unit,
    onReplayIntro: () -> Unit,
    dao: app.nagikura.data.local.FinanceDao,
    container: app.nagikura.AppContainer,
    section: String,
    onSection: (String) -> Unit,
) {
    val destinations = listOf(
        "overview" to stringResource(R.string.more_overview),
    ) + moreGroups.flatMap { it.pages }.map { it.id to stringResource(it.title) }
    if (section == "overview") {
        MoreOverview(onSelect = onSection)
        return
    }

    BackHandler { onSection("overview") }
    Column {
        Box(Modifier.padding(horizontal = NkSpacing.screenHorizontal.dp)) {
            NkSectionMenu(
                label = stringResource(R.string.choose_section),
                options = destinations,
                selectedId = section,
                onSelect = onSection,
                tag = "more_section_menu",
            )
        }
        key(section) {
            NkRouteFade {
                when (section) {
                    "accounts" -> AccountsScreen(env, state, glassMode, viewModel)
                    else -> ScreenColumn {
                        when (section) {
                            "categories" -> CategoriesSection(state, glassMode, viewModel)
                            "debts" -> DebtsSection(env, state, glassMode, viewModel)
                            "splits" -> SplitsSection(env, state, glassMode, viewModel)
                            "sms" -> SmsSection(
                                env, state, glassMode, viewModel, settings,
                                onSettingsChange, container,
                            )
                            else -> SettingsSection(
                                env = env,
                                state = state,
                                glassMode = glassMode,
                                settings = settings,
                                onSettingsChange = onSettingsChange,
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = onLanguageSelected,
                                selectedCalendar = selectedCalendar,
                                onCalendarSelected = onCalendarSelected,
                                onReplayIntro = onReplayIntro,
                                dao = dao,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    container: app.nagikura.AppContainer,
) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var confirming by remember { mutableStateOf<SmsDraftEntity?>(null) }
    var importFrom by remember {
        mutableStateOf(env.dateNumeric(LocalDate.now().minusYears(1)))
    }
    var importTo by remember { mutableStateOf(env.dateNumeric(LocalDate.now())) }
    val receivePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) status = "denied"
    }
    val importPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            status = "denied"
        } else {
            status = "importing"
            scope.launch {
                val from = env.parseDate(importFrom)?.atStartOfDay(
                    java.time.ZoneId.systemDefault(),
                )?.toInstant()?.toEpochMilli() ?: 0L
                val to = env.parseDate(importTo)?.plusDays(1)?.atStartOfDay(
                    java.time.ZoneId.systemDefault(),
                )?.toInstant()?.toEpochMilli() ?: System.currentTimeMillis()
                val result = withContext(Dispatchers.IO) {
                    SmsImport.import(context, container, from, to)
                }
                status = "imported:${result.imported}:${result.skippedDuplicates}"
            }
        }
    }
    NkSectionTitle(stringResource(R.string.sms_title))
    Text(text = stringResource(R.string.sms_explain_receive), color = tokens.textSecondary)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.sms_enable_receive),
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = settings.smsReceiveEnabled,
            onCheckedChange = { enabled ->
                onSettingsChange { it.copy(smsReceiveEnabled = enabled) }
                if (enabled &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECEIVE_SMS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    receivePermission.launch(Manifest.permission.RECEIVE_SMS)
                }
            },
        )
    }
    Text(text = stringResource(R.string.sms_explain_import), color = tokens.textSecondary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NkTextField(
            importFrom,
            { importFrom = it },
            stringResource(R.string.filter_from),
            modifier = Modifier.weight(1f),
        )
        NkTextField(
            importTo,
            { importTo = it },
            stringResource(R.string.filter_to),
            modifier = Modifier.weight(1f),
        )
    }
    NkButton(
        text = stringResource(R.string.sms_import_button),
        onClick = { importPermission.launch(Manifest.permission.READ_SMS) },
        modifier = Modifier.fillMaxWidth(),
    )
    when {
        status == "importing" -> Text(
            text = stringResource(R.string.sms_importing),
            color = tokens.textSecondary,
        )
        status == "denied" -> Text(
            text = stringResource(R.string.sms_permission_denied),
            color = tokens.warning,
        )
        status?.startsWith("imported:") == true -> {
            val parts = (status ?: "").split(":")
            Text(
                text = stringResource(
                    R.string.sms_imported_count,
                    env.digits(parts[1]),
                    env.digits(parts[2]),
                ),
                color = tokens.success,
            )
        }
    }
    NkSectionTitle(stringResource(R.string.sms_review))
    if (state.smsDrafts.isEmpty()) NkEmptyState(stringResource(R.string.sms_no_drafts))
    state.smsDrafts.forEach { draft ->
        NkCard {
            Text(
                text = stringResource(R.string.sms_draft_from, draft.bank),
                color = tokens.textPrimary,
            )
            Text(
                text = env.date(LocalDate.ofEpochDay(draft.dateEpochDay)) + " · " +
                    draft.sender +
                    (draft.accountHint?.let { " · $it" } ?: ""),
                color = tokens.textSecondary,
            )
            Text(
                text = env.money(
                    if (draft.type == "INCOME") draft.amountMinor else -draft.amountMinor,
                    draft.currency,
                    signed = true,
                ),
                color = if (draft.type == "INCOME") tokens.success else tokens.danger,
            )
            draft.balanceMinor?.let { balance ->
                Text(
                    text = stringResource(
                        R.string.balance_label,
                        env.money(balance, draft.currency),
                    ),
                    color = tokens.textMuted,
                )
            }
            if (draft.duplicate) {
                Text(
                    text = "⚠ " + stringResource(R.string.sms_duplicate),
                    color = tokens.warning,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NkButton(
                    text = stringResource(R.string.confirm),
                    onClick = { confirming = draft },
                    modifier = Modifier.weight(1f),
                )
                NkButton(
                    text = stringResource(R.string.dismiss),
                    onClick = { viewModel.dismissSmsDraft(draft) },
                    primary = false,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    confirming?.let { draft ->
        SmsConfirmForm(env, state, glassMode, draft, onDismiss = { confirming = null }) {
            accountId, categoryId, edited ->
            if (edited != draft) viewModel.updateSmsDraft(edited)
            viewModel.confirmSmsDraft(edited, accountId, categoryId)
            confirming = null
        }
    }
}

@Composable
private fun SmsConfirmForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    draft: SmsDraftEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long?, SmsDraftEntity) -> Unit,
) {
    val accounts = state.accounts.filter { !it.archived && it.currency == draft.currency }
    var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var amount by remember {
        mutableStateOf(Money.minorToPlain(draft.amountMinor, draft.currency))
    }
    var dateText by remember {
        mutableStateOf(env.dateNumeric(LocalDate.ofEpochDay(draft.dateEpochDay)))
    }
    var error by remember { mutableStateOf(false) }
    val categories = state.categories.filter { it.kind == draft.type && !it.archived }
    FormDialog(
        title = stringResource(R.string.sms_review),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val amountMinor = Money.parseToMinor(amount, draft.currency)
            val date = env.parseDate(dateText)
            if (accountId == null || amountMinor == null || amountMinor <= 0 ||
                date == null || categoryId == null
            ) {
                error = true
            } else {
                onConfirm(
                    accountId ?: 0,
                    categoryId,
                    draft.copy(amountMinor = amountMinor, dateEpochDay = date.toEpochDay()),
                )
            }
        },
    ) {
        if (accounts.isEmpty()) NkEmptyState(stringResource(R.string.need_account_first))
        NkSectionTitle(stringResource(R.string.account))
        ChipSelector(
            options = accounts.map { it.id.toString() to "${it.name} ${it.currency}" },
            selectedId = accountId?.toString(),
            onSelect = { accountId = it.toLongOrNull() },
        )
        NkSectionTitle(stringResource(R.string.category))
        ChipSelector(
            options = categories.map { it.id.toString() to categoryDisplayName(it) },
            selectedId = categoryId?.toString(),
            onSelect = { categoryId = it.toLongOrNull() },
        )
        NkTextField(
            amount,
            { amount = it },
            stringResource(R.string.amount),
            keyboardType = KeyboardType.Decimal,
        )
        NkTextField(dateText, { dateText = it }, stringResource(R.string.date))
    }
}

@Composable
private fun SettingsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    selectedCalendar: AppCalendar,
    onCalendarSelected: (AppCalendar) -> Unit,
    onReplayIntro: () -> Unit,
    dao: app.nagikura.data.local.FinanceDao,
) {
    val tokens = LocalNkTokens.current
    var showGallery by remember { mutableStateOf(false) }
    var page by rememberSaveable { mutableStateOf("preferences") }
    NkSectionMenu(
        label = stringResource(R.string.settings_title),
        options = listOf(
            "preferences" to stringResource(R.string.preferences_title),
            "appearance" to stringResource(R.string.appearance_title),
            "privacy" to stringResource(R.string.settings_privacy),
            "about" to stringResource(R.string.about_title),
        ),
        selectedId = page,
        onSelect = { page = it },
        tag = "settings_section_menu",
    )
    when (page) {
        "preferences" -> {
            LanguageScreen(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = onLanguageSelected,
                selectedCalendar = selectedCalendar,
                onCalendarSelected = onCalendarSelected,
            )
            RemindersSettings(settings, onSettingsChange)
        }
        "appearance" -> {
            AppearancePicker(
                selected = settings.appearance,
                onSelect = { appearance ->
                    onSettingsChange { it.copy(appearance = appearance) }
                },
            )
            ReducedTransparencyRow(
                enabled = settings.reducedTransparency,
                onChange = { enabled ->
                    onSettingsChange { it.copy(reducedTransparency = enabled) }
                },
            )
            ThemePicker(
                selectedThemeId = settings.themeId,
                dark = tokens.dark,
                onSelect = { themeId -> onSettingsChange { it.copy(themeId = themeId) } },
                modifier = Modifier.height(420.dp),
            )
        }
        "privacy" -> {
            LockSettings(settings, onSettingsChange)
            BackupSection(env, state, dao)
        }
        else -> {
            NkButton(
                text = stringResource(R.string.replay_intro),
                onClick = onReplayIntro,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
            NkButton(
                text = stringResource(R.string.design_gallery),
                onClick = { showGallery = !showGallery },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
            if (showGallery) DesignGallery(mode = glassMode)
        }
    }
}

@Composable
private fun RemindersSettings(
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    var days by remember(settings.reminderDaysBefore) {
        mutableStateOf(settings.reminderDaysBefore.toString())
    }
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    NkSectionTitle(stringResource(R.string.reminders_title))
    Text(text = stringResource(R.string.reminder_explain), color = tokens.textSecondary)
    NkTextField(
        value = days,
        onValueChange = { value ->
            days = value
            Money.normalizeDigits(value).toIntOrNull()?.let { parsed ->
                onSettingsChange { it.copy(reminderDaysBefore = parsed.coerceIn(0, 30)) }
            }
        },
        label = stringResource(R.string.reminder_days),
        keyboardType = KeyboardType.Number,
    )
    NkButton(
        text = stringResource(R.string.sms_grant_permission),
        onClick = {
            if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
            ) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun LockSettings(
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
) {
    val tokens = LocalNkTokens.current
    var pin by remember { mutableStateOf("") }
    var delay by remember(settings.lockDelayMinutes) {
        mutableStateOf(settings.lockDelayMinutes.toString())
    }
    NkSectionTitle(stringResource(R.string.lock_title))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.lock_enable),
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = settings.lockEnabled,
            onCheckedChange = { enabled ->
                onSettingsChange { it.copy(lockEnabled = enabled) }
            },
        )
    }
    NkTextField(
        value = pin,
        onValueChange = { pin = it.filter(Char::isDigit).take(12) },
        label = stringResource(R.string.lock_pin),
        keyboardType = KeyboardType.NumberPassword,
    )
    NkButton(
        text = stringResource(R.string.lock_set_pin),
        onClick = {
            if (pin.length >= 4) {
                val salt = PinHasher.newSalt()
                val hash = PinHasher.hash(pin, salt)
                onSettingsChange {
                    it.copy(pinSalt = salt, pinHash = hash, lockEnabled = true)
                }
                pin = ""
            }
        },
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
    NkTextField(
        value = delay,
        onValueChange = { value ->
            delay = value
            Money.normalizeDigits(value).toIntOrNull()?.let { parsed ->
                onSettingsChange { it.copy(lockDelayMinutes = parsed.coerceIn(0, 1440)) }
            }
        },
        label = stringResource(R.string.lock_delay),
        keyboardType = KeyboardType.Number,
    )
}

@Composable
private fun BackupSection(
    env: UiEnv,
    state: FinanceState,
    dao: app.nagikura.data.local.FinanceDao,
) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var passphrase by remember { mutableStateOf("") }
    var restoreMode by remember { mutableStateOf("replace") }
    var status by remember { mutableStateOf<String?>(null) }
    var pendingRestore by remember { mutableStateOf<ByteArray?>(null) }
    val categoryNames = state.categories.associate { it.id to categoryDisplayName(it) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null && passphrase.isNotEmpty()) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val json = BackupData.exportJson(dao)
                        val bytes = BackupCrypto.encrypt(
                            json.toByteArray(Charsets.UTF_8),
                            passphrase.toCharArray(),
                        )
                        context.contentResolver.openOutputStream(uri)?.use {
                            it.write(bytes)
                        } != null
                    } catch (e: Exception) {
                        false
                    }
                }
                status = if (ok) "backup_done" else "failed"
            }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                pendingRestore = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.use {
                            it.readBytes()
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                if (pendingRestore == null) status = "failed"
            }
        }
    }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        val bytes = CsvExport.build(
                            transactions = state.transactions,
                            accounts = state.accounts,
                            categoryName = { categoryNames[it.id] ?: it.name },
                            categories = state.categories,
                            calendar = env.calendar,
                            language = env.language,
                            systemLocales = env.systemLocales,
                        )
                        context.contentResolver.openOutputStream(uri)?.use {
                            it.write(bytes)
                        } != null
                    } catch (e: Exception) {
                        false
                    }
                }
                status = if (ok) "csv_done" else "failed"
            }
        }
    }
    NkSectionTitle(stringResource(R.string.backup_title))
    Text(text = stringResource(R.string.backup_explain), color = tokens.textSecondary)
    NkTextField(
        value = passphrase,
        onValueChange = { passphrase = it },
        label = stringResource(R.string.passphrase),
        keyboardType = KeyboardType.Password,
    )
    NkButton(
        text = stringResource(R.string.backup_export),
        onClick = {
            if (passphrase.isEmpty()) {
                status = "failed"
            } else {
                exportLauncher.launch("nagikura-backup.nkbk")
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
    ChipSelector(
        options = listOf(
            "replace" to stringResource(R.string.restore_replace),
            "merge" to stringResource(R.string.restore_merge),
        ),
        selectedId = restoreMode,
        onSelect = { restoreMode = it },
    )
    NkButton(
        text = stringResource(R.string.backup_restore),
        onClick = { restoreLauncher.launch(arrayOf("*/*")) },
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
    NkButton(
        text = stringResource(R.string.csv_export),
        onClick = { csvLauncher.launch("nagikura-transactions.csv") },
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
    when (status) {
        "backup_done" -> Text(
            text = stringResource(R.string.backup_done),
            color = tokens.success,
        )
        "restore_done" -> Text(
            text = stringResource(R.string.restore_done),
            color = tokens.success,
        )
        "csv_done" -> Text(
            text = stringResource(R.string.csv_done),
            color = tokens.success,
        )
        "failed" -> Text(
            text = stringResource(R.string.backup_failed),
            color = tokens.danger,
        )
    }
    pendingRestore?.let { bytes ->
        ConfirmDialog(
            text = stringResource(R.string.restore_confirm),
            onDismiss = { pendingRestore = null },
            onConfirm = {
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        val plain = BackupCrypto.decrypt(bytes, passphrase.toCharArray())
                            ?: return@withContext false
                        BackupData.restoreJson(
                            dao,
                            plain.toString(Charsets.UTF_8),
                            replace = restoreMode == "replace",
                        )
                    }
                    status = if (ok) "restore_done" else "failed"
                    pendingRestore = null
                }
            },
        )
    }
}
