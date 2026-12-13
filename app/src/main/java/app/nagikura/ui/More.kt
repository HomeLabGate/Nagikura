// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import android.Manifest
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.design.ReducedTransparencyRow
import app.nagikura.design.NkPalettes
import app.nagikura.design.ThemePreviewCard
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageScreen
import app.nagikura.lock.PinHasher
import app.nagikura.settings.AppSettings
import app.nagikura.sms.SmsAlerts
import app.nagikura.sms.SmsImport
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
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
    onReplayTour: () -> Unit,
    requestedSmsDraft: Long?,
    onSmsDraftOpened: () -> Unit,
    dao: app.nagikura.data.local.FinanceDao,
    container: app.nagikura.AppContainer,
    openAccounts: Boolean,
    onAccountsOpened: () -> Unit,
) {
    val listState = rememberLazyListState()
    var expanded by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val dark = LocalNkTokens.current.dark
    LaunchedEffect(openAccounts) {
        if (openAccounts) {
            if ("accounts" !in expanded) expanded = ArrayList(expanded + "accounts")
            listState.scrollToItem(0)
            onAccountsOpened()
        }
    }
    val context = LocalContext.current
    var reviewId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(requestedSmsDraft) {
        val id = requestedSmsDraft ?: return@LaunchedEffect
        reviewId = dao.smsDraft(id)?.id
        if ("sms" !in expanded) expanded = ArrayList(expanded + "sms")
        val groupIndex = moreGroups.takeWhile { group -> group.pages.none { it.id == "sms" } }
            .sumOf { group -> 1 + group.pages.sumOf { 1 + if (it.id in expanded) 1 else 0 } }
        listState.scrollToItem(groupIndex)
        onSmsDraftOpened()
    }
    MorePageLayout(
        listState = listState,
        expanded = expanded,
        onToggle = { id ->
            expanded = ArrayList(if (id in expanded) expanded - id else expanded + id)
        },
        palettes = NkPalettes.all,
        themeRow = { palette ->
            ThemePreviewCard(
                palette = palette,
                dark = dark,
                selected = palette.id == settings.themeId,
                onClick = { onSettingsChange { it.copy(themeId = palette.id) } },
            )
        },
    ) { section ->
        when (section) {
            "accounts" -> AccountsSection(env, state, glassMode, viewModel)
            "categories" -> CategoriesSection(state, glassMode, viewModel)
            "debts" -> DebtsSection(env, state, glassMode, viewModel)
            "splits" -> SplitsSection(env, state, glassMode, viewModel)
            "sms" -> SmsSection(env, state, glassMode, viewModel, settings, onSettingsChange, container)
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
                    onSelect = { appearance -> onSettingsChange { it.copy(appearance = appearance) } },
                )
                ReducedTransparencyRow(
                    enabled = settings.reducedTransparency,
                    onChange = { enabled -> onSettingsChange { it.copy(reducedTransparency = enabled) } },
                )
            }
            "privacy" -> {
                LockSettings(settings, onSettingsChange)
                BackupSection(env, state, dao)
            }
            "about" -> AboutSection(glassMode, onReplayIntro, onReplayTour)
        }
    }
    state.smsDrafts.firstOrNull { it.id == reviewId }?.let { draft ->
        SmsConfirmForm(env, state, glassMode, draft, onDismiss = { reviewId = null }) {
            account, category, edited ->
            viewModel.confirmSmsDraft(edited, account, category)
            SmsAlerts.cancel(context, draft.id)
            reviewId = null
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
    val importPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            status = "denied"
        } else {
            status = "importing"
            scope.launch {
                val from = env.parseDate(importFrom)
                val to = env.parseDate(importTo)
                if (from == null || to == null || to < from) {
                    status = "dates"
                    return@launch
                }
                val zone = java.time.ZoneId.systemDefault()
                try {
                    val result = withContext(Dispatchers.IO) {
                        SmsImport.import(
                            context, container,
                            from.atStartOfDay(zone).toInstant().toEpochMilli(),
                            to.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1,
                        )
                    }
                    status = "imported:${result.imported}:${result.skippedDuplicates}"
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    status = "failed"
                }
            }
        }
    }
    NkSectionTitle(stringResource(R.string.sms_title))
    SmsPermissionControls(settings, onSettingsChange)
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
        status == "dates" -> Text(stringResource(R.string.invalid_input), color = tokens.warning)
        status == "failed" -> Text(stringResource(R.string.sms_import_failed), color = tokens.warning)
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
                    onClick = {
                        viewModel.dismissSmsDraft(draft)
                        SmsAlerts.cancel(context, draft.id)
                    },
                    primary = false,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    confirming?.let { draft ->
        SmsConfirmForm(env, state, glassMode, draft, onDismiss = { confirming = null }) {
            accountId, categoryId, edited ->
            viewModel.confirmSmsDraft(edited, accountId, categoryId)
            SmsAlerts.cancel(context, draft.id)
            confirming = null
        }
    }
}

@Composable
private fun SmsPermissionControls(
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
) {
    val context = LocalContext.current
    val tokens = LocalNkTokens.current
    val manager = context.getSystemService(NotificationManager::class.java)
    fun allowed(permission: String) = ContextCompat.checkSelfPermission(context, permission) ==
        PackageManager.PERMISSION_GRANTED
    var smsGranted by remember { mutableStateOf(allowed(Manifest.permission.RECEIVE_SMS)) }
    var notificationsGranted by remember { mutableStateOf(manager.areNotificationsEnabled()) }
    var denied by rememberSaveable { mutableStateOf(false) }
    fun refresh() {
        smsGranted = allowed(Manifest.permission.RECEIVE_SMS)
        notificationsGranted = manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(SmsAlerts.CHANNEL_ID)?.importance !=
            NotificationManager.IMPORTANCE_NONE
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }
    val notifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        refresh()
        onSettingsChange { it.copy(smsAlertsEnabled = granted && notificationsGranted) }
        denied = !granted
    }
    val sms = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        refresh()
        onSettingsChange { it.copy(smsReceiveEnabled = granted) }
        denied = !granted
    }
    Text(stringResource(R.string.sms_explain_receive), color = tokens.textSecondary)
    SmsSwitch(
        stringResource(R.string.sms_enable_receive), settings.smsReceiveEnabled && smsGranted,
        tag = "watch_bank_sms",
    ) {
        denied = false
        if (!it) onSettingsChange { current ->
            current.copy(smsReceiveEnabled = false, smsAlertsEnabled = false)
        } else if (smsGranted) {
            onSettingsChange { current -> current.copy(smsReceiveEnabled = true) }
        } else {
            sms.launch(Manifest.permission.RECEIVE_SMS)
        }
    }
    Text(stringResource(R.string.sms_alert_explain), color = tokens.textSecondary)
    SmsSwitch(
        stringResource(R.string.sms_alert_channel),
        settings.smsAlertsEnabled && notificationsGranted,
        enabled = settings.smsReceiveEnabled && smsGranted,
        tag = "bank_sms_alerts",
    ) { enabled ->
        denied = false
        when {
            !enabled -> onSettingsChange { it.copy(smsAlertsEnabled = false) }
            notificationsGranted -> onSettingsChange { it.copy(smsAlertsEnabled = true) }
            !allowed(Manifest.permission.POST_NOTIFICATIONS) ->
                notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        }
    }
    if (denied || settings.smsReceiveEnabled && !smsGranted) {
        Text(stringResource(R.string.sms_permission_denied), color = tokens.warning)
        NkButton(
            stringResource(R.string.sms_open_settings),
            onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)))
            },
            primary = false,
        )
    }
}

@Composable
private fun SmsSwitch(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    tag: String,
    onChange: (Boolean) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = LocalNkTokens.current.textPrimary)
        Switch(
            checked = checked, onCheckedChange = onChange, enabled = enabled,
            modifier = Modifier.testTag(tag),
        )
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
private fun AboutSection(
    glassMode: GlassMode,
    onReplayIntro: () -> Unit,
    onReplayTour: () -> Unit,
) {
    val context = LocalContext.current
    var noBrowser by remember { mutableStateOf(false) }
    NkButton(
        text = stringResource(R.string.check_updates),
        onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(
                    "https://github.com/PouryaFA81/Nagikura/releases/latest",
                )))
            } catch (_: ActivityNotFoundException) {
                noBrowser = true
            }
        },
        modifier = Modifier.fillMaxWidth(),
        icon = R.drawable.more_settings,
        testTag = "github_updates",
    )
    if (noBrowser) Text(stringResource(R.string.update_no_browser))
    NkButton(
        text = stringResource(R.string.tour_replay),
        onClick = onReplayTour,
        testTag = "replay_tour",
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
    var showGallery by rememberSaveable { mutableStateOf(false) }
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
