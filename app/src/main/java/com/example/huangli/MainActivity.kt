package com.example.huangli

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.huangli.data.remote.RemoteHolidaySync
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.remote.PlayInAppUpdateController
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.util.Consumer
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huangli.data.AppContainer
import com.example.huangli.domain.model.BiometricHardwareStatus
import com.example.huangli.reminder.ReminderScheduler
import com.example.huangli.ui.HuangliApp
import com.example.huangli.ui.HuangliViewModel
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.ProvideAppLanguage
import com.example.huangli.ui.i18n.resolveAuto
import com.example.huangli.ui.security.AppLockScreen
import com.example.huangli.ui.security.BiometricAuthHelper
import com.example.huangli.ui.theme.HuangliTheme
import com.example.huangli.ui.widget.WidgetPinHelperDialog
import com.example.huangli.widget.HuangliAppWidgetProvider
import com.example.huangli.widget.PinWidgetOutcome
import com.example.huangli.widget.WidgetLayoutKind
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private var playUpdateController: PlayInAppUpdateController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RemoteHolidaySync.loadCachedImmediately(applicationContext)
        val updateController = PlayInAppUpdateController(this).also {
            playUpdateController = it
            it.checkAndStartFlexibleUpdate(this)
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        val initialWidgetAction = intent?.getStringExtra(HuangliAppWidgetProvider.EXTRA_WIDGET_ACTION)

        setContent {
            val personalizationRepository = remember {
                AppContainer.personalizationRepository(applicationContext)
            }
            val personalization by personalizationRepository.state.collectAsStateWithLifecycle()
            val dailyRecordsRepository = remember {
                AppContainer.dailyRecordsRepository(applicationContext)
            }
            val dailyRecords by dailyRecordsRepository.state.collectAsStateWithLifecycle()
            val appLockRepository = remember {
                AppContainer.appLockRepository(applicationContext)
            }
            val appLockState by appLockRepository.state.collectAsStateWithLifecycle()
            var biometricStatus by remember {
                mutableStateOf(BiometricAuthHelper.detectHardwareStatus(applicationContext))
            }
            val backendRepository = remember {
                AppContainer.backendRepository(applicationContext)
            }
            val cloudState by backendRepository.state.collectAsStateWithLifecycle()
            val remoteContent by backendRepository.remoteContent.collectAsStateWithLifecycle()
            val electionFavoritesRepository = remember {
                AppContainer.electionFavoritesRepository(applicationContext)
            }
            val savedElections by electionFavoritesRepository.state.collectAsStateWithLifecycle()
            val installedWidgetCount by HuangliAppWidgetProvider.installedWidgetCount.collectAsStateWithLifecycle()
            val uiScope = rememberCoroutineScope()
            var showWidgetGuideDialog by remember { mutableStateOf(false) }
            var widgetPinBlocked by remember { mutableStateOf(false) }

            var widgetAction by remember { mutableStateOf(initialWidgetAction) }
            var widgetActionNonce by remember { mutableIntStateOf(if (initialWidgetAction != null) 1 else 0) }

            DisposableEffect(Unit) {
                val listener = Consumer<Intent> { newIntent ->
                    val act = newIntent.getStringExtra(HuangliAppWidgetProvider.EXTRA_WIDGET_ACTION)
                    if (!act.isNullOrBlank()) {
                        widgetAction = act
                        widgetActionNonce += 1
                    }
                }
                addOnNewIntentListener(listener)
                onDispose { removeOnNewIntentListener(listener) }
            }

            var foregroundStartedMs by remember { mutableStateOf(0L) }
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, appLockRepository) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            if (!isChangingConfigurations) {
                                appLockRepository.onAppBackgrounded()
                                if (foregroundStartedMs > 0L) {
                                    val elapsedSec = ((android.os.SystemClock.elapsedRealtime() - foregroundStartedMs) / 1000L).coerceIn(0L, 14_400L)
                                    foregroundStartedMs = 0L
                                    if (elapsedSec >= 3L) {
                                        lifecycleScope.launch { runCatching { backendRepository.reportUsageDuration(elapsedSec) } }
                                    }
                                }
                            }
                        }
                        Lifecycle.Event.ON_START -> {
                            foregroundStartedMs = android.os.SystemClock.elapsedRealtime()
                            appLockRepository.onAppForegrounded()
                            lifecycleScope.launch { backendRepository.reportDailyActiveIfNeeded() }
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            biometricStatus = BiometricAuthHelper.detectHardwareStatus(applicationContext)
                            HuangliAppWidgetProvider.syncInstalledCount(applicationContext)
                            ReminderScheduler.syncAll(applicationContext)
                            playUpdateController?.onResume()
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(Unit) {
                backendRepository.refreshPublicContent()
                RemoteHolidaySync.syncIfNeeded(applicationContext)
                ReminderScheduler.syncAll(applicationContext)
                HuangliAppWidgetProvider.syncInstalledCount(applicationContext)
                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
            }

            ProvideAppLanguage(appLanguage = personalization.language) {
                HuangliTheme(
                    themeMode = personalization.themeMode,
                    largeText = personalization.largeText,
                ) {
                    val viewModel: HuangliViewModel = viewModel(factory = HuangliViewModel.Factory)
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                    Box(modifier = Modifier.fillMaxSize()) {
                        HuangliApp(
                            uiState = uiState,
                            onSelectDate = viewModel::selectDate,
                            onPreviousDay = viewModel::previousDay,
                            onNextDay = viewModel::nextDay,
                            onToday = viewModel::goToToday,
                            onChangeMonth = viewModel::changeMonth,
                            baziCalculator = AppContainer.baziCalculator,
                            electionCalculator = AppContainer.electionCalculator,
                            personalizationState = personalization,
                            dailyRecordsState = dailyRecords,
                            isFavorite = personalizationRepository::isFavorite,
                            onToggleFavorite = personalizationRepository::toggleFavorite,
                            onDisplayNameChange = personalizationRepository::setDisplayName,
                            onDefaultGenderChange = personalizationRepository::setDefaultGender,
                            onOccupationChange = personalizationRepository::setOccupation,
                            onHobbiesChange = personalizationRepository::setHobbies,
                            onSyncProfile = { backendRepository.syncProfileIfLoggedIn() },
                            onLanguageChange = { lang ->
                                personalizationRepository.setLanguage(lang)
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onThemeChange = personalizationRepository::setThemeMode,
                            onLargeTextChange = personalizationRepository::setLargeText,
                            onReminderChange = { enabled, hour, minute ->
                                personalizationRepository.setReminder(enabled, hour, minute)
                                if (enabled) {
                                    ReminderScheduler.schedule(applicationContext, hour, minute)
                                } else {
                                    ReminderScheduler.cancel(applicationContext)
                                }
                            },
                            onDirectionWealthReminderChange = { enabled, hour, minute ->
                                personalizationRepository.setDirectionWealthReminder(enabled, hour, minute)
                                if (enabled && personalizationRepository.state.value.directionWealthBazi != null) {
                                    ReminderScheduler.scheduleDirectionWealth(applicationContext, hour, minute)
                                } else {
                                    ReminderScheduler.cancelDirectionWealth(applicationContext)
                                }
                            },
                            onBaziUsed = personalizationRepository::setActiveBazi,
                            onRemoveSavedBazi = personalizationRepository::removeFavorite,
                            savedElections = savedElections,
                            onRemoveSavedElection = electionFavoritesRepository::remove,
                            onSaveBirthProfile = { profile ->
                                personalizationRepository.setPersonalBirthProfile(profile)
                                lifecycleScope.launch { backendRepository.syncProfileIfLoggedIn() }
                            },
                            onSaveCalendarNotes = { batch ->
                                dailyRecordsRepository.upsertNotes(batch)
                                batch.forEach { note ->
                                    if (!note.isCompleted && note.reminderAtEpochMillis != null) {
                                        ReminderScheduler.scheduleCalendarNote(applicationContext, note)
                                    } else {
                                        ReminderScheduler.cancelCalendarNote(applicationContext, note)
                                    }
                                }
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onToggleNoteComplete = { note ->
                                dailyRecordsRepository.toggleNoteCompleted(note.id)
                                val updated = dailyRecordsRepository.state.value.notes.firstOrNull { it.id == note.id }
                                if (updated != null && !updated.isCompleted && updated.reminderAtEpochMillis != null) {
                                    ReminderScheduler.scheduleCalendarNote(applicationContext, updated)
                                } else {
                                    ReminderScheduler.cancelCalendarNote(applicationContext, note)
                                }
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onDeleteCalendarNote = { note ->
                                ReminderScheduler.cancelCalendarNote(applicationContext, note)
                                dailyRecordsRepository.deleteNote(note.id)
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onDeleteCalendarNoteSeries = { seriesId ->
                                val removed = dailyRecordsRepository.deleteNoteSeries(seriesId)
                                ReminderScheduler.cancelCalendarNotes(applicationContext, removed)
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onSaveLedgerEntry = dailyRecordsRepository::upsertLedgerEntry,
                            onDeleteLedgerEntry = { dailyRecordsRepository.deleteLedgerEntry(it.id) },
                            onMarkLedgerSettled = { dailyRecordsRepository.markLedgerEntrySettled(it.id) },
                            onAddCustomLedgerBook = dailyRecordsRepository::addCustomLedgerBook,
                            onSetInitialAccountBalance = dailyRecordsRepository::setInitialAccountBalance,
                            onSetMonthlyBudget = dailyRecordsRepository::setMonthlyBudgetCents,
                            onSetLedgerCurrency = dailyRecordsRepository::setLedgerCurrency,
                            backendRepository = backendRepository,
                            isCloudLoggedIn = cloudState.isLoggedIn,
                            remoteContentState = remoteContent,
                            appLockState = appLockState,
                            onVerifyCurrentPin = appLockRepository::verifyCurrentPin,
                            onSetPin = { pin, hint ->
                                val ok = appLockRepository.setPin(pin, hint)
                                if (ok) HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                                ok
                            },
                            onDisablePin = {
                                appLockRepository.disableLock()
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onLockTimeoutChange = appLockRepository::setTimeout,
                            biometricStatus = biometricStatus,
                            onToggleBiometric = { wantEnable ->
                                val resolvedLang = personalization.language.resolveAuto()
                                if (!wantEnable) {
                                    appLockRepository.setBiometricEnabled(false)
                                } else {
                                    when (BiometricAuthHelper.detectHardwareStatus(applicationContext).also { biometricStatus = it }) {
                                        BiometricHardwareStatus.READY -> {
                                            BiometricAuthHelper.authenticate(
                                                activity = this@MainActivity,
                                                title = AppLocalization.localize("开启生物识别锁", resolvedLang),
                                                subtitle = AppLocalization.localize("验证指纹或面容后即可启用快捷解锁", resolvedLang),
                                                negativeButtonText = AppLocalization.localize("取消", resolvedLang),
                                                onSuccess = {
                                                    appLockRepository.setBiometricEnabled(true)
                                                },
                                                onErrorMessage = { msg ->
                                                    if (!msg.isNullOrBlank()) {
                                                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                            )
                                        }
                                        BiometricHardwareStatus.NOT_ENROLLED -> {
                                            Toast.makeText(
                                                this@MainActivity,
                                                AppLocalization.localize("请先在手机系统设置中录入指纹或面容", resolvedLang),
                                                Toast.LENGTH_LONG,
                                            ).show()
                                            BiometricAuthHelper.openSystemBiometricEnroll(this@MainActivity)
                                        }
                                        BiometricHardwareStatus.UNSUPPORTED -> Unit
                                    }
                                }
                            },
                            onLockNow = appLockRepository::lockNow,
                            installedWidgetCount = installedWidgetCount,
                            onWidgetThemeChange = { theme ->
                                personalizationRepository.setWidgetTheme(theme)
                                HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                            },
                            onRequestPinWidget = {
                                uiScope.launch {
                                    val outcome = HuangliAppWidgetProvider.requestPinWithVerification(
                                        this@MainActivity,
                                        WidgetLayoutKind.CLASSIC_4X2,
                                    )
                                    if (outcome == PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED) {
                                        widgetPinBlocked = true
                                        showWidgetGuideDialog = true
                                    }
                                }
                            },
                            onOpenWidgetGuide = {
                                widgetPinBlocked = false
                                showWidgetGuideDialog = true
                            },
                            widgetAction = widgetAction,
                            widgetActionNonce = widgetActionNonce,
                            onConsumeWidgetAction = { widgetAction = null },
                        )

                        if (showWidgetGuideDialog) {
                            WidgetPinHelperDialog(
                                currentTheme = personalization.widgetTheme,
                                onSelectTheme = { theme ->
                                    personalizationRepository.setWidgetTheme(theme)
                                    HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                                },
                                wasBlockedBySystem = widgetPinBlocked,
                                onRequestPinKind = { kind ->
                                    uiScope.launch {
                                        val outcome = HuangliAppWidgetProvider.requestPinWithVerification(this@MainActivity, kind)
                                        if (outcome == PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED) {
                                            widgetPinBlocked = true
                                        } else {
                                            showWidgetGuideDialog = false
                                        }
                                    }
                                },
                                onOpenPermissionSettings = {
                                    HuangliAppWidgetProvider.openShortcutPermissionSettings(this@MainActivity)
                                },
                                onGoHomeScreen = {
                                    HuangliAppWidgetProvider.goToHomeScreen(this@MainActivity)
                                },
                                onDismiss = { showWidgetGuideDialog = false },
                            )
                        }

                        if (appLockState.isEnabled && appLockState.isLocked) {
                            val canUseBiometric = appLockState.biometricEnabled &&
                                biometricStatus == BiometricHardwareStatus.READY
                            AppLockScreen(
                                lockState = appLockState,
                                onUnlockAttempt = appLockRepository::verifyAndUnlock,
                                canUseBiometric = canUseBiometric,
                                onRequestBiometricUnlock = if (canUseBiometric) {
                                    { onError ->
                                        val resolvedLang = personalization.language.resolveAuto()
                                        BiometricAuthHelper.authenticate(
                                            activity = this@MainActivity,
                                            title = AppLocalization.localize("解锁每日黄历", resolvedLang),
                                            subtitle = AppLocalization.localize("请验证指纹或面容解锁", resolvedLang),
                                            negativeButtonText = AppLocalization.localize("使用数字密码", resolvedLang),
                                            onSuccess = {
                                                appLockRepository.unlockWithBiometric()
                                            },
                                            onErrorMessage = onError,
                                        )
                                    }
                                } else null,
                                cloudAccountName = cloudState.user?.account?.takeIf { cloudState.isLoggedIn },
                                onVerifyCloudPasswordAndReset = if (cloudState.isLoggedIn && cloudState.user != null) {
                                    { password ->
                                        runCatching {
                                            backendRepository.login(cloudState.user!!.account, password)
                                            appLockRepository.disableLock()
                                            HuangliAppWidgetProvider.notifyUpdate(applicationContext)
                                            true
                                        }.getOrDefault(false)
                                    }
                                } else null,
                            )
                        }
                        val playUpdateDownloaded by updateController.isDownloaded.collectAsStateWithLifecycle()
                        if (playUpdateDownloaded) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 72.dp)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.inverseSurface,
                                tonalElevation = 6.dp,
                                shadowElevation = 6.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "新版本已下载完成，重启即可更新",
                                        color = MaterialTheme.colorScheme.inverseOnSurface,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { updateController.completeUpdate() }) {
                                        Text("立即重启", color = MaterialTheme.colorScheme.inversePrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        playUpdateController?.release()
        playUpdateController = null
        super.onDestroy()
    }
}
