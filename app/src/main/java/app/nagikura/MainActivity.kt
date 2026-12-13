// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura

import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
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
import androidx.core.view.WindowCompat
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
import app.nagikura.design.NkTopBar
import app.nagikura.design.NkPalettes
import app.nagikura.design.NkTextField
import app.nagikura.design.NkTheme
import app.nagikura.design.glassMode
import app.nagikura.design.NkRouteFade
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.FinanceViewModelFactory
import app.nagikura.intro.IntroScreen
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageViewModel
import app.nagikura.language.LanguageViewModelFactory
import app.nagikura.lock.LockTiming
import app.nagikura.lock.PinHasher
import app.nagikura.reminders.ReminderScheduler
import app.nagikura.settings.AppSettings
import app.nagikura.sms.SmsAlerts
import app.nagikura.ui.TourCard
import app.nagikura.ui.tourSteps
import app.nagikura.ui.HomeScreen
import app.nagikura.ui.MoreScreen
import app.nagikura.ui.PlanScreen
import app.nagikura.ui.ReportsSection
import app.nagikura.ui.ScreenColumn
import app.nagikura.ui.TransactionsScreen
import app.nagikura.ui.UiEnv
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private var requestedDraft by mutableStateOf<Long?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readNotification(intent)
    }

    private fun readNotification(intent: Intent) {
        requestedDraft = intent.getLongExtra(SmsAlerts.REVIEW_DRAFT, -1).takeIf { it > 0 }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readNotification(intent)
        val container = (application as NagikuraApplication).container
        val systemLocales = List(resources.configuration.locales.size()) { index ->
            resources.configuration.locales[index]
        }
        setContent {
            NagikuraRoot(container, systemLocales, this, requestedDraft) {
                intent.removeExtra(SmsAlerts.REVIEW_DRAFT)
                requestedDraft = null
            }
        }
    }
}

@Composable
private fun NagikuraRoot(
    container: AppContainer,
    systemLocales: List<java.util.Locale>,
    activity: FragmentActivity,
    requestedDraft: Long?,
    onDraftOpened: () -> Unit,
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
            SideEffect {
                val window = activity.window
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !tokens.dark
                controller.isAppearanceLightNavigationBars = !tokens.dark
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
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
                        requestedDraft = requestedDraft,
                        onDraftOpened = onDraftOpened,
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
    requestedDraft: Long?,
    onDraftOpened: () -> Unit,
) {
    val context = LocalContext.current
    val financeViewModel: FinanceViewModel = viewModel(
        factory = FinanceViewModelFactory(dao),
    )
    val state by financeViewModel.state.collectAsState()
    val knownCurrencies = remember(
        state.accounts, state.budgets, state.goals, state.debts, state.splits,
    ) {
        (state.accounts.map { it.currency } + state.budgets.map { it.currency } +
            state.goals.map { it.currency } + state.debts.map { it.currency } +
            state.splits.map { it.currency }).toSet()
    }
    val env = UiEnv(
        selectedLanguage, selectedCalendar, systemLocales, knownCurrencies,
        state.accounts.firstOrNull { !it.archived }?.currency,
    )
    val batterySaver = remember {
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
    }
    val mode: GlassMode = glassMode(settings.reducedTransparency, batterySaver)
    var tab by rememberSaveable { mutableStateOf("home") }
    var openAccountsInMore by remember { mutableStateOf(false) }
    var showAddTransaction by rememberSaveable { mutableStateOf(false) }
    val tabState = rememberSaveableStateHolder()
    var startupIntroDone by rememberSaveable { mutableStateOf(false) }
    var replayIntro by rememberSaveable { mutableStateOf(false) }
    var tourIndex by rememberSaveable {
        mutableStateOf(if (settings.tourSeen || requestedDraft != null) -1 else 0)
    }
    fun endTour() {
        tourIndex = -1
        onSettingsChange { it.copy(tourSeen = true) }
    }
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
    LaunchedEffect(settings.smsReceiveEnabled, settings.smsAlertsEnabled, settings.lockEnabled) {
        if (!settings.smsReceiveEnabled || !settings.smsAlertsEnabled || settings.lockEnabled) {
            SmsAlerts.cancelAll(context)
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
    LaunchedEffect(locked, requestedDraft) {
        if (!locked && requestedDraft != null) {
            startupIntroDone = true
            replayIntro = false
            tourIndex = -1
            tab = "more"
        }
    }
    when {
        locked -> {
            LockScreen(
                settings = settings,
                activity = activity,
                onUnlocked = { unlocked = true },
            )
        }
        !startupIntroDone || replayIntro -> {
            IntroScreen(
                onFinished = {
                    startupIntroDone = true
                    replayIntro = false
                },
            )
        }
        else -> {
            val items = listOf(
                DockItem("home", stringResource(R.string.tab_home), R.drawable.nav_home),
                DockItem(
                    "transactions", stringResource(R.string.tab_activity), R.drawable.nav_activity,
                ),
                DockItem("plan", stringResource(R.string.tab_plan), R.drawable.nav_plan),
                DockItem("reports", stringResource(R.string.reports_title), R.drawable.nav_reports),
                DockItem("more", stringResource(R.string.tab_more), R.drawable.nav_more),
            )
            BackHandler(tab != "home") { tab = "home" }
            Column(modifier = Modifier.fillMaxSize()) {
                NkTopBar(
                    title = if (tab == "home") stringResource(R.string.app_name)
                    else items.first { it.id == tab }.label,
                    modifier = Modifier.testTag("app_header"),
                )
                Box(modifier = Modifier.weight(1f)) {
                    tabState.SaveableStateProvider(tab) {
                        NkRouteFade {
                            when (tab) {
                                "home" -> HomeScreen(
                                    env = env,
                                    state = state,
                                    onAddTransaction = {
                                        showAddTransaction = true
                                        tab = "transactions"
                                    },
                                    onAccounts = {
                                        openAccountsInMore = true
                                        tab = "more"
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
                                "plan" -> PlanScreen(env, state, mode, financeViewModel)
                                "reports" -> ScreenColumn {
                                    ReportsSection(env, state, showTitle = false)
                                }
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
                                    onReplayTour = { tourIndex = 0; tab = "home" },
                                    requestedSmsDraft = requestedDraft,
                                    onSmsDraftOpened = onDraftOpened,
                                    dao = dao,
                                    container = container,
                                    openAccounts = openAccountsInMore,
                                    onAccountsOpened = { openAccountsInMore = false },
                                )
                            }
                        }
                    }
                }
                if (tourIndex in tourSteps.indices && requestedDraft == null) {
                    TourCard(tourIndex, onSkip = ::endTour) {
                        if (tourIndex == tourSteps.lastIndex) {
                            endTour()
                        } else {
                            tourIndex++
                            tab = tourSteps[tourIndex].tab
                        }
                    }
                }
                NkGlassDock(items, tab, mode, onSelect = { tab = it })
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
