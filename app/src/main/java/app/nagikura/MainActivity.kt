// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura

import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import app.nagikura.date.AppCalendar
import app.nagikura.date.CalendarViewModel
import app.nagikura.date.CalendarViewModelFactory
import app.nagikura.design.DockItem
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkGlassDock
import app.nagikura.design.NkGlassTopBar
import app.nagikura.design.NkPalettes
import app.nagikura.design.NkTextField
import app.nagikura.design.NkTheme
import app.nagikura.design.glassMode
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.FinanceViewModelFactory
import app.nagikura.intro.IntroScreen
import app.nagikura.intro.shouldShowIntro
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageViewModel
import app.nagikura.language.LanguageViewModelFactory
import app.nagikura.lock.LockTiming
import app.nagikura.lock.PinHasher
import app.nagikura.reminders.ReminderScheduler
import app.nagikura.settings.AppSettings
import app.nagikura.ui.AccountsScreen
import app.nagikura.ui.HomeScreen
import app.nagikura.ui.MoreScreen
import app.nagikura.ui.PlanScreen
import app.nagikura.ui.TransactionsScreen
import app.nagikura.ui.UiEnv
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NagikuraApplication).container
        val systemLocales = List(resources.configuration.locales.size()) { index ->
            resources.configuration.locales[index]
        }
        setContent {
            NagikuraRoot(container, systemLocales, this)
        }
    }
}

@Composable
private fun NagikuraRoot(
    container: AppContainer,
    systemLocales: List<java.util.Locale>,
    activity: FragmentActivity,
) {
    val scope = rememberCoroutineScope()
    val languageViewModel: LanguageViewModel = viewModel(
        factory = LanguageViewModelFactory(container.languageRepository),
    )
    val calendarViewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(
            container.calendarRepository,
            languageViewModel.language,
            systemLocales,
        ),
    )
    val selectedLanguage by languageViewModel.language.collectAsState()
    val selectedCalendar by calendarViewModel.calendar.collectAsState()
    val settingsOrNull by container.settingsRepository.settings
        .collectAsState(initial = null)
    val settings = settingsOrNull ?: AppSettings()
    val dao by container.financeDaoFlow.collectAsState()
    val palette = NkPalettes.byId(settings.themeId)
    val layoutDirection = if (selectedLanguage.usesRtl(systemLocales)) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        NkTheme(palette = palette, appearance = settings.appearance) {
            val tokens = LocalNkTokens.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.background),
            ) {
                val financeDao = dao
                if (financeDao == null || settingsOrNull == null) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = tokens.textPrimary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                } else {
                    NagikuraContent(
                        container = container,
                        systemLocales = systemLocales,
                        activity = activity,
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = languageViewModel::selectLanguage,
                        selectedCalendar = selectedCalendar,
                        onCalendarSelected = calendarViewModel::selectCalendar,
                        settings = settings,
                        onSettingsChange = { transform ->
                            scope.launch {
                                container.settingsRepository.update(transform)
                            }
                        },
                        dao = financeDao,
                    )
                }
            }
        }
    }
}

@Composable
private fun NagikuraContent(
    container: AppContainer,
    systemLocales: List<java.util.Locale>,
    activity: FragmentActivity,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    selectedCalendar: AppCalendar,
    onCalendarSelected: (AppCalendar) -> Unit,
    settings: AppSettings,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    dao: app.nagikura.data.local.FinanceDao,
) {
    val context = LocalContext.current
    val financeViewModel: FinanceViewModel = viewModel(
        factory = FinanceViewModelFactory(dao),
    )
    val state by financeViewModel.state.collectAsState()
    val env = UiEnv(selectedLanguage, selectedCalendar, systemLocales)
    val batterySaver = remember {
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
    }
    val mode: GlassMode = glassMode(settings.reducedTransparency, batterySaver)
    var tab by remember { mutableStateOf("home") }
    var showAddTransaction by remember { mutableStateOf(false) }
    var replayIntro by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(false) }
    var lastBackgroundAt by remember { mutableLongStateOf(0L) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumeTick by remember { mutableLongStateOf(0L) }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP ->
                    lastBackgroundAt = System.currentTimeMillis()
                Lifecycle.Event.ON_START -> resumeTick++
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(settings.lockEnabled) {
        if (settings.lockEnabled) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            unlocked = true
        }
    }
    // Re-arm bill reminders whenever rules or the reminder setting change.
    LaunchedEffect(state.recurring, settings.reminderDaysBefore) {
        ReminderScheduler.scheduleAll(context, state.recurring, settings.reminderDaysBefore)
    }
    val canUnlock = settings.pinHash.isNotEmpty() ||
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        ) == BiometricManager.BIOMETRIC_SUCCESS
    val locked = canUnlock && resumeTick >= 0 && LockTiming.shouldLock(
        lockEnabled = settings.lockEnabled,
        lastBackgroundAtMillis = lastBackgroundAt,
        nowMillis = System.currentTimeMillis(),
        delayMinutes = settings.lockDelayMinutes,
        alreadyUnlockedThisSession = unlocked,
    )
    when {
        shouldShowIntro(settings.introSeen, replayIntro) -> {
            IntroScreen(
                onFinished = {
                    replayIntro = false
                    if (!settings.introSeen) {
                        onSettingsChange { it.copy(introSeen = true) }
                    }
                },
            )
        }
        locked -> {
            LockScreen(
                settings = settings,
                activity = activity,
                onUnlocked = { unlocked = true },
            )
        }
        else -> {
            Column(modifier = Modifier.fillMaxSize()) {
                NkGlassTopBar(
                    title = stringResource(R.string.app_name),
                    mode = mode,
                )
                Box(modifier = Modifier.weight(1f)) {
                    when (tab) {
                        "home" -> HomeScreen(
                            env = env,
                            state = state,
                            glassMode = mode,
                            viewModel = financeViewModel,
                            onAddTransaction = {
                                showAddTransaction = true
                                tab = "transactions"
                            },
                        )
                        "transactions" -> TransactionsScreen(
                            env = env,
                            state = state,
                            glassMode = mode,
                            viewModel = financeViewModel,
                            showAddForm = showAddTransaction,
                            onAddFormShown = { showAddTransaction = false },
                        )
                        "accounts" -> AccountsScreen(env, state, mode, financeViewModel)
                        "plan" -> PlanScreen(env, state, mode, financeViewModel)
                        else -> MoreScreen(
                            env = env,
                            state = state,
                            glassMode = mode,
                            viewModel = financeViewModel,
                            settings = settings,
                            onSettingsChange = onSettingsChange,
                            selectedLanguage = selectedLanguage,
                            onLanguageSelected = onLanguageSelected,
                            selectedCalendar = selectedCalendar,
                            onCalendarSelected = onCalendarSelected,
                            onReplayIntro = { replayIntro = true },
                            dao = dao,
                            container = container,
                        )
                    }
                }
                NkGlassDock(
                    items = listOf(
                        DockItem("home", stringResource(R.string.tab_home)),
                        DockItem(
                            "transactions",
                            stringResource(R.string.tab_transactions),
                        ),
                        DockItem("accounts", stringResource(R.string.tab_accounts)),
                        DockItem("plan", stringResource(R.string.tab_plan)),
                        DockItem("more", stringResource(R.string.tab_more)),
                    ),
                    selectedId = tab,
                    mode = mode,
                    onSelect = { tab = it },
                )
            }
        }
    }
}

@Composable
private fun LockScreen(
    settings: AppSettings,
    activity: FragmentActivity,
    onUnlocked: () -> Unit,
) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    val lockTitle = stringResource(R.string.lock_locked_title)
    val biometricAvailable = remember {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("lock_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(96.dp))
        Text(
            text = stringResource(R.string.lock_locked_title),
            color = tokens.textPrimary,
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (settings.pinHash.isNotEmpty()) {
            NkTextField(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(12) },
                label = stringResource(R.string.lock_pin),
                keyboardType = KeyboardType.NumberPassword,
            )
            if (wrong) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = stringResource(R.string.lock_wrong_pin), color = tokens.danger)
            }
            Spacer(modifier = Modifier.height(16.dp))
            NkButton(
                text = stringResource(R.string.lock_unlock),
                onClick = {
                    if (PinHasher.verify(pin, settings.pinSalt, settings.pinHash)) {
                        onUnlocked()
                    } else {
                        wrong = true
                        pin = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "lock_unlock",
            )
        }
        if (biometricAvailable) {
            Spacer(modifier = Modifier.height(16.dp))
            NkButton(
                text = stringResource(R.string.lock_biometric),
                onClick = {
                    val prompt = BiometricPrompt(
                        activity,
                        ContextCompat.getMainExecutor(context),
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(
                                result: BiometricPrompt.AuthenticationResult,
                            ) {
                                onUnlocked()
                            }
                        },
                    )
                    val info = BiometricPrompt.PromptInfo.Builder()
                        .setTitle(lockTitle)
                        .setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                        )
                        .build()
                    prompt.authenticate(info)
                },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
