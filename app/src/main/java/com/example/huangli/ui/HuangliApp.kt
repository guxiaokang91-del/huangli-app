package com.example.huangli.ui

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.huangli.BuildConfig
import com.example.huangli.data.remote.BackendRepository
import com.example.huangli.data.remote.RemoteContentState
import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.calculator.ElectionCalculator
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.AppLockState
import com.example.huangli.domain.model.AppLockTimeout
import com.example.huangli.domain.model.AppThemeMode
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.BiometricHardwareStatus
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.DailyRecordsState
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.domain.model.PersonalBirthProfile
import com.example.huangli.domain.model.PersonalizationState
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.SavedElection
import com.example.huangli.domain.model.WidgetVisualTheme
import com.example.huangli.ui.account.CloudAccountScreen
import com.example.huangli.ui.bazi.BaziScreen
import com.example.huangli.ui.calendar.CalendarScreen
import com.example.huangli.ui.election.ElectionScreen
import com.example.huangli.ui.events.LifeTrajectoryScreen
import com.example.huangli.ui.home.HomeScreen
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.ledger.LedgerScreen
import com.example.huangli.ui.notes.NotesScreen
import com.example.huangli.ui.remote.FixedAdvertisement
import com.example.huangli.ui.remote.PlayReviewPolicy
import com.example.huangli.ui.remote.PlayReviewPromptDialog
import com.example.huangli.ui.remote.PlayReviewStore
import com.example.huangli.ui.remote.SplashAdvertisement
import com.example.huangli.ui.remote.UpdatePrompt
import kotlinx.coroutines.delay
import com.example.huangli.ui.settings.BirthProfileScreen
import com.example.huangli.ui.settings.SettingsScreen
import com.example.huangli.widget.HuangliAppWidgetProvider
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

private sealed class Destination(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit,
) {
    data object Today : Destination(
        route = "today",
        label = "今日",
        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
    )

    data object Calendar : Destination(
        route = "calendar",
        label = "日历",
        icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
    )

    data object Notes : Destination(
        route = "notes",
        label = "记事",
        icon = { Icon(Icons.Outlined.EventNote, contentDescription = null) },
    )

    data object Ledger : Destination(
        route = "ledger",
        label = "记账",
        icon = { Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null) },
    )

    data object Settings : Destination(
        route = "settings",
        label = "我的",
        icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
    )
}

private val destinations = listOf(
    Destination.Today,
    Destination.Calendar,
    Destination.Notes,
    Destination.Ledger,
    Destination.Settings,
)

private const val BAZI_ROUTE_BASE = "bazi"
private const val BAZI_DATE_ARGUMENT = "date"
private const val BAZI_HOUR_ARGUMENT = "hour"
private const val BAZI_MINUTE_ARGUMENT = "minute"
private const val BAZI_GENDER_ARGUMENT = "gender"
private const val BAZI_ROUTE_PATTERN = "$BAZI_ROUTE_BASE/{$BAZI_DATE_ARGUMENT}/{$BAZI_HOUR_ARGUMENT}/{$BAZI_MINUTE_ARGUMENT}/{$BAZI_GENDER_ARGUMENT}"
private const val LIFE_ROUTE_PATTERN = "life/{$BAZI_DATE_ARGUMENT}/{$BAZI_HOUR_ARGUMENT}/{$BAZI_MINUTE_ARGUMENT}/{$BAZI_GENDER_ARGUMENT}"
private fun lifeRoute(request: BaziRequest) = "life/${request.birthDate}/${request.birthHour}/${request.birthMinute}/${request.gender.name}"

private fun baziRoute(date: LocalDate, hour: Int, minute: Int, gender: BaziGender): String =
    "$BAZI_ROUTE_BASE/$date/$hour/$minute/${gender.name}"

@Composable
fun HuangliApp(
    uiState: HuangliUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onChangeMonth: (YearMonth) -> Unit,
    baziCalculator: BaziCalculator,
    electionCalculator: ElectionCalculator,
    personalizationState: PersonalizationState,
    dailyRecordsState: DailyRecordsState,
    isFavorite: (BaziRequest) -> Boolean,
    onToggleFavorite: (BaziRequest) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onDefaultGenderChange: (BaziGender) -> Unit,
    onOccupationChange: (String) -> Unit = {},
    onHobbiesChange: (List<String>) -> Unit = {},
    onSyncProfile: suspend () -> Boolean = { false },
    onLanguageChange: (AppLanguage) -> Unit = {},
    onThemeChange: (AppThemeMode) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onReminderChange: (Boolean, Int, Int) -> Unit,
    onDirectionWealthReminderChange: (Boolean, Int, Int) -> Unit,
    onBaziUsed: (BaziRequest) -> Unit,
    onRemoveSavedBazi: (String) -> Unit,
    savedElections: List<SavedElection> = emptyList(),
    onRemoveSavedElection: (String) -> Unit = {},
    onSaveBirthProfile: (PersonalBirthProfile) -> Unit,
    onSaveCalendarNotes: (List<CalendarNote>) -> Unit,
    onToggleNoteComplete: (CalendarNote) -> Unit = {},
    onDeleteCalendarNote: (CalendarNote) -> Unit,
    onDeleteCalendarNoteSeries: (String) -> Unit = {},
    onSaveLedgerEntry: (LedgerEntry) -> Unit,
    onDeleteLedgerEntry: (LedgerEntry) -> Unit,
    onMarkLedgerSettled: (LedgerEntry) -> Unit = {},
    onAddCustomLedgerBook: (String) -> Unit = {},
    onSetInitialAccountBalance: (String, Long) -> Unit = { _, _ -> },
    onSetMonthlyBudget: (Long) -> Unit = {},
    onSetLedgerCurrency: (LedgerCurrency) -> Unit = {},
    backendRepository: BackendRepository,
    isCloudLoggedIn: Boolean,
    remoteContentState: RemoteContentState,
    appLockState: AppLockState = AppLockState(),
    onVerifyCurrentPin: (String) -> Boolean = { true },
    onSetPin: (String, String) -> Boolean = { _, _ -> true },
    onDisablePin: () -> Unit = {},
    onLockTimeoutChange: (AppLockTimeout) -> Unit = {},
    biometricStatus: BiometricHardwareStatus = BiometricHardwareStatus.UNSUPPORTED,
    onToggleBiometric: (Boolean) -> Unit = {},
    onLockNow: () -> Unit = {},
    installedWidgetCount: Int = 0,
    onWidgetThemeChange: (WidgetVisualTheme) -> Unit = {},
    onRequestPinWidget: () -> Unit = {},
    onOpenWidgetGuide: () -> Unit = {},
    widgetAction: String? = null,
    widgetActionNonce: Int = 0,
    onConsumeWidgetAction: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val openCloudAccount = {
        navController.navigate("cloud-account") { launchSingleTop = true }
    }
    val openProtected: (() -> Unit) -> Unit = { action ->
        if (isCloudLoggedIn) action() else openCloudAccount()
    }

    var autoOpenNoteNonce by rememberSaveable { mutableIntStateOf(0) }
    var focusNoteDateNonce by rememberSaveable { mutableIntStateOf(0) }
    var autoOpenLedgerNonce by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(widgetActionNonce, widgetAction) {
        when (widgetAction) {
            HuangliAppWidgetProvider.ACTION_OPEN_TODAY -> {
                onToday()
                navController.openTopLevel(Destination.Today.route)
                onConsumeWidgetAction()
            }
            HuangliAppWidgetProvider.ACTION_QUICK_ADD_NOTE -> {
                onToday()
                navController.openTopLevel(Destination.Notes.route)
                autoOpenNoteNonce += 1
                onConsumeWidgetAction()
            }
            HuangliAppWidgetProvider.ACTION_QUICK_ADD_LEDGER -> {
                navController.openTopLevel(Destination.Ledger.route)
                autoOpenLedgerNonce += 1
                onConsumeWidgetAction()
            }
        }
    }

    val splashAd = remoteContentState.splashAds.firstOrNull()
    var dismissedSplashId by rememberSaveable { mutableLongStateOf(-1L) }
    val showingSplash = splashAd != null && dismissedSplashId != splashAd.id
    val fixedAd = remoteContentState.fixedAds.firstOrNull()
        ?: remoteContentState.allianceAds.firstOrNull { !it.imageUrl.isNullOrBlank() || !it.title.isBlank() }
    val remoteVersion = if (BuildConfig.ALLOW_SELF_UPDATE) remoteContentState.version?.takeIf { it.updateAvailable && it.downloadUrl.isNotBlank() } else null
    var dismissedVersionCode by rememberSaveable { mutableIntStateOf(-1) }
    val context = LocalContext.current
    val announcementPrefs = remember(context) {
        context.getSharedPreferences("announcement_daily_prefs", Context.MODE_PRIVATE)
    }
    val announcement = remoteContentState.announcements.firstOrNull()
    val announcementKey = announcement?.let { "${it.id}|${it.updatedAt}" }
    var dismissedAnnouncementKey by rememberSaveable {
        mutableStateOf(announcementPrefs.getString("dismissed_announcement_key", "").orEmpty())
    }
    val inlineAnnouncement = announcement?.takeIf {
        announcementKey != null && dismissedAnnouncementKey != announcementKey
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Column {
                    if (currentDestination?.route == Destination.Today.route && fixedAd != null) {
                        FixedAdvertisement(fixedAd)
                    }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { destination ->
                            val isSelected = currentDestination?.hierarchy?.any {
                                it.route == destination.route ||
                                    (destination == Destination.Settings && it.route in setOf("birth-profile", "cloud-account"))
                            } == true
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { navController.openTopLevel(destination.route) },
                                icon = destination.icon,
                                label = { Text(destination.label) },
                            )
                        }
                    }
                }
            },
        ) { contentPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.Today.route,
            ) {
                composable(Destination.Today.route) {
                    HomeScreen(
                        uiState = uiState,
                        contentPadding = contentPadding,
                        displayName = personalizationState.displayName,
                        onSelectDate = onSelectDate,
                        onPreviousDay = onPreviousDay,
                        onNextDay = onNextDay,
                        onToday = onToday,
                        personalBazi = personalizationState.personalBazi.takeIf { isCloudLoggedIn },
                        baziCalculator = baziCalculator,
                        currentLanguage = personalizationState.language,
                        onLanguageChange = onLanguageChange,
                        announcement = inlineAnnouncement,
                        onDismissAnnouncement = {
                            if (announcementKey != null) {
                                announcementPrefs.edit { putString("dismissed_announcement_key", announcementKey) }
                                dismissedAnnouncementKey = announcementKey
                            }
                        },
                        notes = dailyRecordsState.notes,
                        onOpenNotesForSelectedDay = {
                            focusNoteDateNonce += 1
                            navController.openTopLevel(Destination.Notes.route)
                        },
                    )
                }
                composable(Destination.Calendar.route) {
                    CalendarScreen(
                        uiState = uiState,
                        contentPadding = contentPadding,
                        onSelectDate = onSelectDate,
                        onChangeMonth = onChangeMonth,
                        onOpenSelectedDay = {
                            navController.openTopLevel(Destination.Today.route)
                        },
                        onOpenBazi = { hour, minute ->
                            openProtected {
                                navController.navigate(
                                    baziRoute(uiState.selectedDate, hour, minute, personalizationState.defaultGender),
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onOpenElection = {
                            openProtected { navController.navigate("election") { launchSingleTop = true } }
                        },
                        baziCalculator = baziCalculator,
                        defaultGender = personalizationState.defaultGender,
                        personalBazi = personalizationState.personalBazi.takeIf { isCloudLoggedIn },
                        advancedUnlocked = isCloudLoggedIn,
                        onRequireAccount = openCloudAccount,
                        noteDates = dailyRecordsState.notes.mapTo(hashSetOf()) { it.date },
                        allNotes = dailyRecordsState.notes,
                        ledgerEntries = dailyRecordsState.ledgerEntries,
                        ledgerCurrency = dailyRecordsState.ledgerCurrency,
                        selectedDateNoteCount = dailyRecordsState.notes.count { it.date == uiState.selectedDate },
                        onOpenNotesForSelectedDate = { addIfEmpty ->
                            focusNoteDateNonce += 1
                            if (addIfEmpty) autoOpenNoteNonce += 1
                            navController.openTopLevel(Destination.Notes.route)
                        },
                    )
                }
                composable(Destination.Notes.route) {
                    NotesScreen(
                        contentPadding = contentPadding,
                        notes = dailyRecordsState.notes,
                        selectedDate = uiState.selectedDate,
                        onSelectDate = onSelectDate,
                        onSaveNotes = onSaveCalendarNotes,
                        onToggleNoteComplete = onToggleNoteComplete,
                        onDeleteNote = onDeleteCalendarNote,
                        onDeleteNoteSeries = onDeleteCalendarNoteSeries,
                        autoOpenAddNonce = autoOpenNoteNonce,
                        onConsumeAutoOpenAdd = { autoOpenNoteNonce = 0 },
                        focusDateNonce = focusNoteDateNonce,
                        onConsumeFocusDate = { focusNoteDateNonce = 0 },
                    )
                }
                composable(Destination.Ledger.route) {
                    LedgerScreen(
                        contentPadding = contentPadding,
                        entries = dailyRecordsState.ledgerEntries,
                        availableBooks = dailyRecordsState.allLedgerBooks,
                        initialAccountBalances = dailyRecordsState.initialAccountBalances,
                        onSave = onSaveLedgerEntry,
                        onDelete = onDeleteLedgerEntry,
                        onMarkSettled = onMarkLedgerSettled,
                        onAddBook = onAddCustomLedgerBook,
                        onSetInitialAccountBalance = onSetInitialAccountBalance,
                        monthlyBudgetCents = dailyRecordsState.monthlyBudgetCents,
                        onSetMonthlyBudget = onSetMonthlyBudget,
                        currency = dailyRecordsState.ledgerCurrency,
                        onSetCurrency = onSetLedgerCurrency,
                        autoOpenAddNonce = autoOpenLedgerNonce,
                        onConsumeAutoOpenAdd = { autoOpenLedgerNonce = 0 },
                    )
                }
                composable(
                    route = "election?savedId={savedId}",
                    arguments = listOf(
                        navArgument("savedId") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                    ),
                ) { entry ->
                    ElectionScreen(
                        initialDate = uiState.selectedDate,
                        calculator = electionCalculator,
                        savedBazi = personalizationState.savedBazi,
                        personalBazi = personalizationState.personalBazi,
                        initialSavedId = entry.arguments?.getString("savedId")?.takeIf { it.isNotBlank() },
                        contentPadding = contentPadding,
                        onOpenDay = { date ->
                            onSelectDate(date)
                            navController.openTopLevel(Destination.Today.route)
                        },
                        onBack = { navController.navigateUp() },
                    )
                }
                composable(
                    route = BAZI_ROUTE_PATTERN,
                    arguments = listOf(
                        navArgument(BAZI_DATE_ARGUMENT) { type = NavType.StringType },
                        navArgument(BAZI_HOUR_ARGUMENT) { type = NavType.IntType },
                        navArgument(BAZI_MINUTE_ARGUMENT) { type = NavType.IntType },
                        navArgument(BAZI_GENDER_ARGUMENT) { type = NavType.StringType },
                    ),
                ) { entry ->
                    val initialDate = entry.arguments
                        ?.getString(BAZI_DATE_ARGUMENT)
                        ?.let { encodedDate -> runCatching { LocalDate.parse(encodedDate) }.getOrNull() }
                        ?: uiState.selectedDate

                    BaziScreen(
                        initialDate = initialDate,
                        initialHour = entry.arguments?.getInt(BAZI_HOUR_ARGUMENT)
                            ?: LocalTime.now(ZoneId.of("Asia/Shanghai")).hour,
                        initialMinute = entry.arguments?.getInt(BAZI_MINUTE_ARGUMENT)
                            ?: LocalTime.now(ZoneId.of("Asia/Shanghai")).minute,
                        initialGender = entry.arguments?.getString(BAZI_GENDER_ARGUMENT)
                            ?.let { runCatching { BaziGender.valueOf(it) }.getOrNull() }
                            ?: personalizationState.defaultGender,
                        calculator = baziCalculator,
                        contentPadding = contentPadding,
                        isFavorite = isFavorite,
                        onToggleFavorite = onToggleFavorite,
                        onChartUsed = onBaziUsed,
                        personalBazi = personalizationState.personalBazi,
                        onBack = { navController.navigateUp() },
                        onOpenLife = { request -> navController.navigate(lifeRoute(request)) },
                    )
                }
                composable(Destination.Settings.route) {
                    SettingsScreen(
                        contentPadding = contentPadding,
                        state = personalizationState,
                        onDisplayNameChange = onDisplayNameChange,
                        onDefaultGenderChange = onDefaultGenderChange,
                        onOccupationChange = onOccupationChange,
                        onHobbiesChange = onHobbiesChange,
                        onSyncProfile = onSyncProfile,
                        onLanguageChange = onLanguageChange,
                        onThemeChange = onThemeChange,
                        onLargeTextChange = onLargeTextChange,
                        onReminderChange = onReminderChange,
                        onDirectionWealthReminderChange = onDirectionWealthReminderChange,
                        onOpenSavedBazi = { saved: SavedBazi ->
                            openProtected {
                                navController.navigate(
                                    baziRoute(
                                        LocalDate.parse(saved.birthDate),
                                        saved.birthHour,
                                        saved.birthMinute,
                                        saved.gender,
                                    ),
                                )
                            }
                        },
                        onRemoveSavedBazi = { id -> openProtected { onRemoveSavedBazi(id) } },
                        savedElections = savedElections,
                        onOpenSavedElection = { saved: SavedElection ->
                            openProtected {
                                navController.navigate("election?savedId=${Uri.encode(saved.id)}") {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onRemoveSavedElection = { id -> openProtected { onRemoveSavedElection(id) } },
                        onEditBirthProfile = {
                            openProtected { navController.navigate("birth-profile") { launchSingleTop = true } }
                        },
                        onOpenPersonalBazi = {
                            openProtected {
                                personalizationState.personalBirthProfile?.let { profile ->
                                    navController.navigate(baziRoute(profile.solarDate, profile.birthHour, profile.birthMinute, profile.gender))
                                }
                            }
                        },
                        onOpenPersonalElection = {
                            openProtected { navController.navigate("election") { launchSingleTop = true } }
                        },
                        onOpenLife = {
                            openProtected {
                                personalizationState.personalBirthProfile?.let { navController.navigate(lifeRoute(it.toRequest())) }
                            }
                        },
                        onOpenCloudAccount = openCloudAccount,
                        isCloudLoggedIn = isCloudLoggedIn,
                        appLockState = appLockState,
                        onVerifyCurrentPin = onVerifyCurrentPin,
                        onSetPin = onSetPin,
                        onDisablePin = onDisablePin,
                        onLockTimeoutChange = onLockTimeoutChange,
                        biometricStatus = biometricStatus,
                        onToggleBiometric = onToggleBiometric,
                        onLockNow = onLockNow,
                        installedWidgetCount = installedWidgetCount,
                        onWidgetThemeChange = onWidgetThemeChange,
                        onRequestPinWidget = onRequestPinWidget,
                        onOpenWidgetGuide = onOpenWidgetGuide,
                    )
                }
                composable("cloud-account") {
                    CloudAccountScreen(
                        repository = backendRepository,
                        contentPadding = contentPadding,
                        onBack = { navController.navigateUp() },
                    )
                }
                composable("birth-profile") {
                    BirthProfileScreen(
                        profile = personalizationState.personalBirthProfile,
                        defaultGender = personalizationState.defaultGender,
                        contentPadding = contentPadding,
                        onSave = onSaveBirthProfile,
                        onBack = { navController.navigateUp() },
                    )
                }
                composable(
                    LIFE_ROUTE_PATTERN,
                    arguments = listOf(
                        navArgument(BAZI_DATE_ARGUMENT) { type = NavType.StringType },
                        navArgument(BAZI_HOUR_ARGUMENT) { type = NavType.IntType },
                        navArgument(BAZI_MINUTE_ARGUMENT) { type = NavType.IntType },
                        navArgument(BAZI_GENDER_ARGUMENT) { type = NavType.StringType },
                    ),
                ) { entry ->
                    val args = requireNotNull(entry.arguments)
                    val lifeRequest = BaziRequest(
                        LocalDate.parse(args.getString(BAZI_DATE_ARGUMENT)),
                        args.getInt(BAZI_HOUR_ARGUMENT),
                        args.getInt(BAZI_MINUTE_ARGUMENT),
                        BaziGender.valueOf(requireNotNull(args.getString(BAZI_GENDER_ARGUMENT))),
                    )
                    val profile = personalizationState.personalBirthProfile?.takeIf { it.toRequest() == lifeRequest }
                    LifeTrajectoryScreen(
                        request = lifeRequest,
                        contentPadding = contentPadding,
                        marriageContext = com.example.huangli.data.real.events.MarriageContext(
                            status = profile?.marriageStatus ?: com.example.huangli.domain.model.MarriageStatus.UNKNOWN,
                            marriageYear = profile?.marriageYear,
                        ),
                        onBack = { navController.navigateUp() },
                    )
                }
            }
        }
        if (showingSplash) {
            splashAd?.let { ad -> SplashAdvertisement(ad) { dismissedSplashId = ad.id } }
        }
    }

    val showingVersion = !showingSplash && remoteVersion != null && dismissedVersionCode != remoteVersion.versionCode
    if (showingVersion) {
        UpdatePrompt(
            version = requireNotNull(remoteVersion),
            onDismiss = { dismissedVersionCode = requireNotNull(remoteVersion).versionCode },
        )
    }

    var showPlayReviewPrompt by rememberSaveable { mutableStateOf(false) }
    var playReviewHandledThisSession by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!BuildConfig.IS_PLAY_CHANNEL) return@LaunchedEffect
        val now = System.currentTimeMillis()
        val updated = PlayReviewPolicy.recordLaunch(PlayReviewStore.load(context), now)
        PlayReviewStore.save(context, updated)
        if (PlayReviewPolicy.shouldPrompt(updated, now, isPlayChannel = true)) {
            delay(PlayReviewPolicy.randomShowDelayMs())
            if (!playReviewHandledThisSession) {
                showPlayReviewPrompt = true
            }
        }
    }

    if (BuildConfig.IS_PLAY_CHANNEL && showPlayReviewPrompt && !showingSplash && !showingVersion) {
        PlayReviewPromptDialog(
            onRateNow = {
                playReviewHandledThisSession = true
                showPlayReviewPrompt = false
                PlayReviewStore.save(context, PlayReviewPolicy.onRatedOrOptOut(PlayReviewStore.load(context)))
            },
            onLater = {
                playReviewHandledThisSession = true
                showPlayReviewPrompt = false
                PlayReviewStore.save(
                    context,
                    PlayReviewPolicy.onDeferred(PlayReviewStore.load(context), System.currentTimeMillis()),
                )
            },
            onNever = {
                playReviewHandledThisSession = true
                showPlayReviewPrompt = false
                PlayReviewStore.save(context, PlayReviewPolicy.onRatedOrOptOut(PlayReviewStore.load(context)))
            },
        )
    }
}

/** 底部四个入口只打开一级页面，不恢复排盘、择日等旧详情栈。 */
private fun NavHostController.openTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) {
            saveState = false
        }
        launchSingleTop = true
        restoreState = false
    }
}
