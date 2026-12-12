package com.example.huangli.ui.settings

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.AppLockState
import com.example.huangli.domain.model.AppLockTimeout
import com.example.huangli.domain.model.AppThemeMode
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BiometricHardwareStatus
import com.example.huangli.domain.model.BirthCalendarType
import com.example.huangli.domain.model.ElectionGrade
import com.example.huangli.domain.model.ElectionSlot
import com.example.huangli.domain.model.PersonalizationState
import com.example.huangli.domain.model.PROFILE_HOBBIES
import com.example.huangli.domain.model.PROFILE_OCCUPATIONS
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.SavedElection
import com.example.huangli.domain.model.WidgetVisualTheme
import com.example.huangli.reminder.ReminderScheduler
import com.example.huangli.ui.common.GanzhiText
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.ui.i18n.localizedLabel
import kotlinx.coroutines.launch
import com.example.huangli.ui.i18n.trLang
import com.example.huangli.ui.security.AppLockDisableDialog
import com.example.huangli.ui.security.AppLockSetupDialog
import com.example.huangli.ui.theme.HuangliTheme
import com.example.huangli.ui.widget.previewColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private enum class SettingsSubPage(val title: String) {
    ROOT("我的"),
    BASIC_PROFILE("基础个人资料"),
    BIRTH_AND_DESTINY("出生资料与命理"),
    SAVED_CHARTS("收藏排盘"),
    SAVED_ELECTIONS("我的择吉列表"),
    WIDGET_STUDIO("桌面小组件"),
    APP_LOCK("应用密码锁"),
    DAILY_REMINDERS("每日提醒设置"),
    DISPLAY_AND_LANG("显示与多语言"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    state: PersonalizationState,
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
    onOpenSavedBazi: (SavedBazi) -> Unit,
    onRemoveSavedBazi: (String) -> Unit,
    savedElections: List<SavedElection> = emptyList(),
    onOpenSavedElection: (SavedElection) -> Unit = {},
    onRemoveSavedElection: (String) -> Unit = {},
    onEditBirthProfile: () -> Unit,
    onOpenPersonalBazi: () -> Unit,
    onOpenPersonalElection: () -> Unit,
    onOpenLife: () -> Unit,
    onOpenCloudAccount: () -> Unit,
    isCloudLoggedIn: Boolean,
    appLockState: AppLockState = AppLockState(),
    onVerifyCurrentPin: (String) -> Boolean = { true },
    onSetPin: (pin: String, hint: String) -> Boolean = { _, _ -> true },
    onDisablePin: () -> Unit = {},
    onLockTimeoutChange: (AppLockTimeout) -> Unit = {},
    biometricStatus: BiometricHardwareStatus = BiometricHardwareStatus.UNSUPPORTED,
    onToggleBiometric: (Boolean) -> Unit = {},
    onLockNow: () -> Unit = {},
    installedWidgetCount: Int = 0,
    onWidgetThemeChange: (WidgetVisualTheme) -> Unit = {},
    onRequestPinWidget: () -> Unit = {},
    onOpenWidgetGuide: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeSubPageName by rememberSaveable { mutableStateOf(SettingsSubPage.ROOT.name) }
    val activeSubPage = SettingsSubPage.valueOf(activeSubPageName)

    BackHandler(enabled = activeSubPage != SettingsSubPage.ROOT) {
        activeSubPageName = SettingsSubPage.ROOT.name
    }

    var showReminderTimePicker by remember { mutableStateOf(false) }
    var showDirectionTimePicker by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showPinDisableDialog by remember { mutableStateOf(false) }
    var pendingEnableBiometricAfterPin by remember { mutableStateOf(false) }
    var profileSyncHint by remember { mutableStateOf<String?>(null) }
    var profileSyncBusy by remember { mutableStateOf(false) }
    val settingsScope = rememberCoroutineScope()

    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    var notificationsAllowed by remember { mutableStateOf(ReminderScheduler.areNotificationsEnabled(context)) }
    var exactAlarmsAllowed by remember { mutableStateOf(ReminderScheduler.canScheduleExactAlarms(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsAllowed = ReminderScheduler.areNotificationsEnabled(context)
                exactAlarmsAllowed = ReminderScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsAllowed = ReminderScheduler.areNotificationsEnabled(context)
        if (granted && notificationsAllowed) {
            onReminderChange(true, state.reminderHour, state.reminderMinute)
        } else {
            ReminderScheduler.openNotificationSettings(context)
        }
    }
    val directionNotificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsAllowed = ReminderScheduler.areNotificationsEnabled(context)
        if (granted && notificationsAllowed) {
            onDirectionWealthReminderChange(
                true,
                state.directionWealthReminderHour,
                state.directionWealthReminderMinute,
            )
        } else {
            ReminderScheduler.openNotificationSettings(context)
        }
    }

    if (showPinSetupDialog) {
        AppLockSetupDialog(
            requireCurrentPin = appLockState.isEnabled,
            onVerifyCurrentPin = onVerifyCurrentPin,
            onConfirmNewPin = { pin, hint ->
                val ok = onSetPin(pin, hint)
                if (ok && pendingEnableBiometricAfterPin) {
                    pendingEnableBiometricAfterPin = false
                    onToggleBiometric(true)
                }
                ok
            },
            onDismiss = {
                pendingEnableBiometricAfterPin = false
                showPinSetupDialog = false
            },
        )
    }
    if (showPinDisableDialog) {
        AppLockDisableDialog(
            onVerifyCurrentPin = onVerifyCurrentPin,
            onDisableConfirmed = onDisablePin,
            onDismiss = { showPinDisableDialog = false },
        )
    }
    if (showReminderTimePicker) {
        ReminderTimePicker(
            title = "黄历提醒时间",
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { hour, minute ->
                onReminderChange(state.dailyReminderEnabled, hour, minute)
                showReminderTimePicker = false
            },
        )
    }
    if (showDirectionTimePicker) {
        ReminderTimePicker(
            title = "方向旺财提醒时间",
            initialHour = state.directionWealthReminderHour,
            initialMinute = state.directionWealthReminderMinute,
            onDismiss = { showDirectionTimePicker = false },
            onConfirm = { hour, minute ->
                onDirectionWealthReminderChange(state.directionWealthReminderEnabled, hour, minute)
                showDirectionTimePicker = false
            },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            end = 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 26.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (activeSubPage == SettingsSubPage.ROOT) {
            // 1. Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("我的", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("个人中心与功能设置", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }

            // 2. Basic Profile & Cloud Summary Hero Card
            item {
                MeBasicHeroCard(
                    displayName = state.displayName,
                    defaultGender = state.defaultGender,
                    hasBirthProfile = state.personalBirthProfile != null,
                    isCloudLoggedIn = isCloudLoggedIn,
                    onEditBasicProfile = { activeSubPageName = SettingsSubPage.BASIC_PROFILE.name },
                    onOpenCloud = onOpenCloudAccount,
                    onOpenMyBazi = onOpenPersonalBazi,
                    onOpenMyElection = onOpenPersonalElection,
                    onOpenMyLife = onOpenLife,
                )
            }

            // 3. Group 1 — 命理与个人档案
            item {
                MenuSectionCard(groupTitle = "命理与个人档案") {
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.AutoAwesome,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "出生资料与命理",
                        statusText = if (state.personalBirthProfile != null) "已设置" else "去设置",
                        onClick = { activeSubPageName = SettingsSubPage.BIRTH_AND_DESTINY.name },
                    )
                    MenuDivider()
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.StarOutline,
                        iconTint = Color(0xFFB6761B),
                        title = "排盘收藏夹",
                        statusText = if (state.savedBazi.isNotEmpty()) "${state.savedBazi.size} 份" else "暂无",
                        onClick = { activeSubPageName = SettingsSubPage.SAVED_CHARTS.name },
                    )
                    MenuDivider()
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.EventAvailable,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        title = "我的择吉列表",
                        statusText = if (savedElections.isNotEmpty()) "${savedElections.size} 条" else "暂无",
                        testTag = "open_saved_elections",
                        onClick = { activeSubPageName = SettingsSubPage.SAVED_ELECTIONS.name },
                    )
                }
            }

            // 4. Group 2 — 桌面、提醒与隐私
            item {
                MenuSectionCard(groupTitle = "桌面、提醒与隐私") {
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.Widgets,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        title = "桌面黄历小组件",
                        statusText = if (installedWidgetCount > 0) "${state.widgetTheme.shortName} · 已添${installedWidgetCount}" else state.widgetTheme.shortName,
                        onClick = { activeSubPageName = SettingsSubPage.WIDGET_STUDIO.name },
                    )
                    MenuDivider()
                    val lockStatusLabel = if (appLockState.isEnabled) {
                        val modeLabel = if (appLockState.biometricEnabled && biometricStatus == BiometricHardwareStatus.READY) {
                            "密码+生物锁"
                        } else {
                            "已保护"
                        }
                        "$modeLabel · ${appLockState.timeout.displayName}"
                    } else {
                        "未开启"
                    }
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.Shield,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "应用密码锁",
                        statusText = lockStatusLabel,
                        onClick = { activeSubPageName = SettingsSubPage.APP_LOCK.name },
                    )
                    MenuDivider()
                    val reminderStatus = when {
                        state.dailyReminderEnabled -> "%02d:%02d".format(state.reminderHour, state.reminderMinute)
                        state.directionWealthReminderEnabled -> "%02d:%02d".format(state.directionWealthReminderHour, state.directionWealthReminderMinute)
                        else -> "未开启"
                    }
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.Notifications,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        title = "每日提醒设置",
                        statusText = reminderStatus,
                        onClick = { activeSubPageName = SettingsSubPage.DAILY_REMINDERS.name },
                    )
                }
            }

            // 5. Group 3 — 账号与基础偏好
            item {
                MenuSectionCard(groupTitle = "账号与基础设置") {
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.CloudSync,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "账号与云备份",
                        statusText = if (isCloudLoggedIn) "已登录" else "未登录",
                        testTag = "open_cloud_account",
                        onClick = onOpenCloudAccount,
                    )
                    MenuDivider()
                    SettingsMenuButtonRow(
                        icon = Icons.Outlined.Palette,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        title = "显示与多语言",
                        statusText = "${state.language.localizedLabel(currentLang)} · ${state.themeMode.displayName}",
                        onClick = { activeSubPageName = SettingsSubPage.DISPLAY_AND_LANG.name },
                    )
                }
            }
        } else {
            // Sub-page Top Navigation Bar
            item {
                SubPageTopBar(
                    title = activeSubPage.title,
                    onBack = { activeSubPageName = SettingsSubPage.ROOT.name },
                )
            }

            when (activeSubPage) {
                SettingsSubPage.BASIC_PROFILE -> {
                    item {
                        PreferenceCard(title = "基础个人资料") {
                            OutlinedTextField(
                                value = state.displayName,
                                onValueChange = {
                                    onDisplayNameChange(it)
                                    profileSyncHint = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("称呼") },
                                singleLine = true,
                            )
                            Text("默认性别", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BaziGender.entries.forEach { gender ->
                                    FilterChip(
                                        selected = state.defaultGender == gender,
                                        onClick = {
                                            onDefaultGenderChange(gender)
                                            profileSyncHint = null
                                        },
                                        label = { Text(gender.displayName) },
                                    )
                                }
                            }

                            Text("职业", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PROFILE_OCCUPATIONS.forEach { item ->
                                    val picked = state.occupation == item
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onOccupationChange(item)
                                                profileSyncHint = null
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(
                                            width = if (picked) 1.5.dp else 1.dp,
                                            color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                    ) {
                                        Text(
                                            text = item,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                            color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }

                            Text("兴趣爱好（可多选，最多5项）", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PROFILE_HOBBIES.forEach { item ->
                                    val picked = item in state.hobbies
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                val next = if (picked) {
                                                    state.hobbies - item
                                                } else if (state.hobbies.size < 5) {
                                                    state.hobbies + item
                                                } else {
                                                    state.hobbies
                                                }
                                                onHobbiesChange(next)
                                                profileSyncHint = null
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (picked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(
                                            width = if (picked) 1.5.dp else 1.dp,
                                            color = if (picked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                    ) {
                                        Text(
                                            text = item,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                            color = if (picked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (profileSyncBusy) return@Button
                                    profileSyncBusy = true
                                    profileSyncHint = null
                                    settingsScope.launch {
                                        val synced = runCatching { onSyncProfile() }.getOrDefault(false)
                                        profileSyncHint = when {
                                            synced -> "已保存并同步到云端"
                                            isCloudLoggedIn -> "已保存到本机，联网后将自动同步"
                                            else -> "已保存到本机"
                                        }
                                        profileSyncBusy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !profileSyncBusy,
                            ) {
                                Text(if (isCloudLoggedIn) "保存并同步资料" else "保存资料")
                            }
                            profileSyncHint?.let { hint ->
                                Text(
                                    text = hint,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                SettingsSubPage.BIRTH_AND_DESTINY -> {
                    item {
                        PreferenceCard(title = "我的出生资料") {
                            if (!isCloudLoggedIn) {
                                Text("出生资料及其排盘、择吉和人生分析需注册或登录后使用。", color = MaterialTheme.colorScheme.primary)
                            }
                            val profile = state.personalBirthProfile
                            if (profile == null) {
                                Text("单独保存自己的出生日期、时刻与性别，排盘和择吉日可直接调用。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text(BirthProfileCalendar.format(profile.enteredDate), fontWeight = FontWeight.SemiBold)
                                val otherCalendar = if (profile.enteredDate.calendar == BirthCalendarType.SOLAR) BirthCalendarType.LUNAR else BirthCalendarType.SOLAR
                                Text(BirthProfileCalendar.format(BirthProfileCalendar.fromSolar(profile.solarDate, otherCalendar)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${"%02d:%02d".format(profile.birthHour, profile.birthMinute)} · ${profile.gender.displayName} · 北京时间")
                                Text(
                                    when (profile.marriageStatus) {
                                        com.example.huangli.domain.model.MarriageStatus.MARRIED -> "婚姻：已婚 · ${profile.marriageYear}年结婚"
                                        com.example.huangli.domain.model.MarriageStatus.UNMARRIED -> "婚姻：未婚"
                                        com.example.huangli.domain.model.MarriageStatus.UNKNOWN -> "婚姻：未设置（建议补充，避免已婚后仍提示首次结婚）"
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OutlinedButton(onEditBirthProfile, modifier = Modifier.fillMaxWidth().testTag("edit_birth_profile")) {
                                Text(if (profile == null) "设置出生资料" else "修改出生资料")
                            }
                            if (profile != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = onOpenPersonalBazi,
                                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("open_my_bazi"),
                                    ) {
                                        Text("我的排盘", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = onOpenPersonalElection,
                                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("open_my_election"),
                                    ) {
                                        Text("我的择吉日", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                OutlinedButton(onOpenLife, Modifier.fillMaxWidth().testTag("open_my_life")) {
                                    Text("人生分析 · 财运 / 官运 / 婚姻 / 桃花", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                SettingsSubPage.SAVED_CHARTS -> {
                    if (!isCloudLoggedIn) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("注册或登录后使用排盘收藏。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(onClick = onOpenCloudAccount, modifier = Modifier.fillMaxWidth()) { Text("注册或登录") }
                                }
                            }
                        }
                    } else if (state.savedBazi.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    "暂时没有收藏，在八字排盘页点击右上角星标即可收藏。",
                                    Modifier.padding(18.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(state.savedBazi.size, key = { state.savedBazi[it].id }) { index ->
                            SavedBaziRow(
                                saved = state.savedBazi[index],
                                onOpen = { onOpenSavedBazi(state.savedBazi[index]) },
                                onRemove = { onRemoveSavedBazi(state.savedBazi[index].id) },
                            )
                        }
                    }
                }

                SettingsSubPage.SAVED_ELECTIONS -> {
                    if (!isCloudLoggedIn) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("注册或登录后使用我的择吉列表。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Button(onClick = onOpenCloudAccount, modifier = Modifier.fillMaxWidth()) { Text("注册或登录") }
                                }
                            }
                        }
                    } else {
                        item {
                            OutlinedButton(
                                onClick = onOpenPersonalElection,
                                modifier = Modifier.fillMaxWidth().testTag("saved_elections_open_finder"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("前往择吉日筛选")
                            }
                        }
                        if (savedElections.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                ) {
                                    Text(
                                        "暂时没有收藏的吉日时段，在「择吉日」筛选后点击收藏即可保存到这里。",
                                        Modifier.padding(18.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            items(savedElections.size, key = { savedElections[it].id }) { index ->
                                SavedElectionRow(
                                    saved = savedElections[index],
                                    onOpen = { onOpenSavedElection(savedElections[index]) },
                                    onRemove = { onRemoveSavedElection(savedElections[index].id) },
                                )
                            }
                        }
                    }
                }

                SettingsSubPage.WIDGET_STUDIO -> {
                    item {
                        WidgetSettingsSubPageCard(
                            widgetTheme = state.widgetTheme,
                            installedWidgetCount = installedWidgetCount,
                            onWidgetThemeChange = onWidgetThemeChange,
                            onRequestPinWidget = onRequestPinWidget,
                            onOpenWidgetGuide = onOpenWidgetGuide,
                        )
                    }
                }

                SettingsSubPage.APP_LOCK -> {
                    item {
                        AppLockSettingsSubPageCard(
                            appLockState = appLockState,
                            biometricStatus = biometricStatus,
                            onToggleLock = { wantEnable ->
                                pendingEnableBiometricAfterPin = false
                                if (wantEnable) showPinSetupDialog = true else showPinDisableDialog = true
                            },
                            onToggleBiometric = { wantBio ->
                                if (wantBio && !appLockState.isEnabled) {
                                    pendingEnableBiometricAfterPin = true
                                    showPinSetupDialog = true
                                } else {
                                    onToggleBiometric(wantBio)
                                }
                            },
                            onLockTimeoutChange = onLockTimeoutChange,
                            onChangePin = {
                                pendingEnableBiometricAfterPin = false
                                showPinSetupDialog = true
                            },
                            onLockNow = onLockNow,
                        )
                    }
                }

                SettingsSubPage.DAILY_REMINDERS -> {
                    item {
                        PreferenceCard(title = "每日提醒") {
                            if (!notificationsAllowed) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            "系统通知权限未开启，提醒将无法弹出横幅或响铃。",
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        OutlinedButton(onClick = { ReminderScheduler.openNotificationSettings(context) }) {
                                            Text("开启通知")
                                        }
                                    }
                                }
                            } else if (!exactAlarmsAllowed) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            "开启“闹钟和提醒”精准权限后，日历记事与每日提醒才能准点弹出。",
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        OutlinedButton(onClick = { ReminderScheduler.openExactAlarmSettings(context) }) {
                                            Text("去授权")
                                        }
                                    }
                                }
                            }

                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                    Text("黄历提醒", fontWeight = FontWeight.SemiBold)
                                    Text("每天准点推送今日宜忌", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = state.dailyReminderEnabled,
                                    onCheckedChange = { enabled ->
                                        if (!enabled) {
                                            onReminderChange(false, state.reminderHour, state.reminderMinute)
                                        } else if (ReminderScheduler.areNotificationsEnabled(context)) {
                                            onReminderChange(true, state.reminderHour, state.reminderMinute)
                                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            ReminderScheduler.openNotificationSettings(context)
                                        }
                                    },
                                )
                            }
                            if (state.dailyReminderEnabled) {
                                OutlinedButton(
                                    onClick = { showReminderTimePicker = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Outlined.Schedule, null)
                                    Text(
                                        "提醒时间  ${"%02d:%02d".format(state.reminderHour, state.reminderMinute)}",
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.tertiary)
                                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                    Text("方向旺财", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (state.directionWealthBazi == null) {
                                            "请先设置出生资料或查看一次排盘"
                                        } else if (state.personalBirthProfile == null) {
                                            "当前沿用最近排盘，建议设置出生资料"
                                        } else {
                                            "每天判断，符合方向日才推送"
                                        },
                                        color = if (state.directionWealthBazi == null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                                Switch(
                                    checked = state.directionWealthReminderEnabled,
                                    enabled = state.directionWealthBazi != null,
                                    onCheckedChange = { enabled ->
                                        if (!enabled) {
                                            onDirectionWealthReminderChange(
                                                false,
                                                state.directionWealthReminderHour,
                                                state.directionWealthReminderMinute,
                                            )
                                        } else if (ReminderScheduler.areNotificationsEnabled(context)) {
                                            onDirectionWealthReminderChange(
                                                true,
                                                state.directionWealthReminderHour,
                                                state.directionWealthReminderMinute,
                                            )
                                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            directionNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            ReminderScheduler.openNotificationSettings(context)
                                        }
                                    },
                                )
                            }
                            state.directionWealthBazi?.let { active ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("提醒使用 · ${active.label}", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${active.birthDate}  ${"%02d:%02d".format(active.birthHour, active.birthMinute)}  ${active.gender.displayName}",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            "身强、中和取财星方位；身弱取印星、比劫方位。",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            if (state.directionWealthReminderEnabled) {
                                OutlinedButton(
                                    onClick = { showDirectionTimePicker = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Outlined.Schedule, null)
                                    Text(
                                        "提醒时间  ${"%02d:%02d".format(state.directionWealthReminderHour, state.directionWealthReminderMinute)}",
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (ReminderScheduler.sendImmediateTestReminder(context)) {
                                        Toast.makeText(
                                            context,
                                            trLang(currentLang, "测试通知已发送，请查看顶部通知栏", "Test alert sent — check your notification shade", "測試通知已發送，請查看頂部通知欄"),
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    } else {
                                        ReminderScheduler.openNotificationSettings(context)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("send_test_reminder"),
                            ) {
                                Text("立即发送测试提醒")
                            }
                        }
                    }
                }

                SettingsSubPage.DISPLAY_AND_LANG -> {
                    item {
                        PreferenceCard(title = "显示与多语言") {
                            Text("界面语言", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                AppLanguage.entries.forEach { langOption ->
                                    FilterChip(
                                        selected = state.language == langOption,
                                        onClick = { onLanguageChange(langOption) },
                                        modifier = Modifier.testTag("lang_${langOption.name.lowercase()}"),
                                        label = { Text(langOption.localizedLabel(currentLang)) },
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Text("主题", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                AppThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = state.themeMode == mode,
                                        onClick = { onThemeChange(mode) },
                                        label = { Text(mode.displayName) },
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            ToggleRow("大号字体", state.largeText, onLargeTextChange)
                        }
                    }
                }

                SettingsSubPage.ROOT -> Unit
            }
        }
    }
}

@Composable
private fun MeBasicHeroCard(
    displayName: String,
    defaultGender: BaziGender,
    hasBirthProfile: Boolean,
    isCloudLoggedIn: Boolean,
    onEditBasicProfile: () -> Unit,
    onOpenCloud: () -> Unit,
    onOpenMyBazi: () -> Unit,
    onOpenMyElection: () -> Unit,
    onOpenMyLife: () -> Unit,
) {
    val currentLang = LocalAppLanguage.current
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF7B191E), Color(0xFFA02E28), Color(0xFFB54235)),
    )
    val trimmedName = displayName.trim()
    val avatarChar = if (trimmedName.isNotEmpty()) {
        trimmedName.take(1).uppercase()
    } else if (currentLang == ResolvedLanguage.EN) {
        "A"
    } else {
        "吉"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 3.dp,
        color = Color.Transparent,
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onEditBasicProfile),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x2EFFEAAD),
                        modifier = Modifier
                            .size(50.dp)
                            .border(1.2.dp, Color(0x88FFE29A), CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            androidx.compose.material3.Text(
                                text = avatarChar,
                                color = Color(0xFFFFF8E8),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (trimmedName.isEmpty()) {
                                Text(
                                    text = "点击设置称呼",
                                    color = Color(0xFFFFFBF2),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            } else {
                                androidx.compose.material3.Text(
                                    text = trimmedName,
                                    color = Color(0xFFFFFBF2),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = Color(0xFFFFDFA0),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = if (isCloudLoggedIn) "默认：${defaultGender.displayName} · 云备份已连接" else "默认：${defaultGender.displayName} · 本地离线使用",
                            color = Color(0xFFFFE4B5),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenCloud),
                ) {
                    Text(
                        text = if (isCloudLoggedIn) "云同步" else "去登录",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = Color(0xFFFFF8EA),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (hasBirthProfile) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroQuickPill(
                        rawLabel = trLang(currentLang, "我的排盘", "My Bazi", "我的排盤"),
                        onClick = onOpenMyBazi,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    HeroQuickPill(
                        rawLabel = trLang(currentLang, "我的择吉", "Lucky Dates", "我的擇吉"),
                        onClick = onOpenMyElection,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    HeroQuickPill(
                        rawLabel = trLang(currentLang, "人生分析", "Life Trends", "人生分析"),
                        onClick = onOpenMyLife,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroQuickPill(
    rawLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = Color.White.copy(alpha = 0.13f),
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Text(
                text = rawLabel,
                color = Color(0xFFFFF6E3),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MenuSectionCard(
    groupTitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = groupTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp),
        )
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
private fun SettingsMenuButtonRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    statusText: String,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    val rowMod = if (testTag != null) {
        Modifier.fillMaxWidth().testTag(testTag)
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowMod
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .padding(start = 12.dp)
                .weight(1f),
        )
        if (statusText.isNotBlank()) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
    )
}

@Composable
private fun SubPageTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回我的")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AppLockSettingsSubPageCard(
    appLockState: AppLockState,
    biometricStatus: BiometricHardwareStatus = BiometricHardwareStatus.UNSUPPORTED,
    onToggleLock: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit = {},
    onLockTimeoutChange: (AppLockTimeout) -> Unit,
    onChangePin: () -> Unit,
    onLockNow: () -> Unit,
) {
    PreferenceCard(title = "密码锁与锁定时机") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Shield, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("应用密码锁", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (appLockState.isEnabled) Color(0xFFDDF3E5) else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = if (appLockState.isEnabled) "已保护" else "未开启",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            color = if (appLockState.isEnabled) Color(0xFF1F6E42) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text("4位数字密码 · 保护记事与账本", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = appLockState.isEnabled,
                onCheckedChange = onToggleLock,
                modifier = Modifier.testTag("toggle_app_lock"),
            )
        }

        // Automatically hidden on low-end phones that lack biometric hardware!
        if (biometricStatus != BiometricHardwareStatus.UNSUPPORTED) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text("生物识别锁（指纹 / 面容）", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = when {
                            biometricStatus == BiometricHardwareStatus.NOT_ENROLLED -> "检测到手机支持生物识别，点击录入后即可开启"
                            !appLockState.isEnabled -> "开启后自动搭配数字密码实现指纹/面容秒开"
                            else -> "解锁时自动唤起系统指纹或面容验证"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = appLockState.isEnabled && appLockState.biometricEnabled && biometricStatus == BiometricHardwareStatus.READY,
                    onCheckedChange = onToggleBiometric,
                    modifier = Modifier.testTag("toggle_biometric_lock"),
                )
            }
        }

        if (appLockState.isEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = "自动锁定时机", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        AppLockTimeout.entries.forEach { option ->
                            val selected = appLockState.timeout == option
                            val optionIcon = when (option) {
                                AppLockTimeout.IMMEDIATE -> Icons.Outlined.Bolt
                                AppLockTimeout.ONE_MINUTE -> Icons.Outlined.Schedule
                                AppLockTimeout.FIVE_MINUTES -> Icons.Outlined.HourglassEmpty
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onLockTimeoutChange(option) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(
                                        imageVector = optionIcon,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = option.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onChangePin,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("改密")
                }
                Button(
                    onClick = onLockNow,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("锁定")
                }
            }
        }
    }
}

@Composable
private fun WidgetSettingsSubPageCard(
    widgetTheme: WidgetVisualTheme,
    installedWidgetCount: Int,
    onWidgetThemeChange: (WidgetVisualTheme) -> Unit,
    onRequestPinWidget: () -> Unit,
    onOpenWidgetGuide: () -> Unit,
) {
    PreferenceCard(title = "样式与配色") {
        Text(
            text = if (installedWidgetCount > 0) "已在桌面添加 ${installedWidgetCount} 个小组件 · 切换配色将实时生效"
            else "提供 4×2 经典通书、2×2 岁时台历、4×3 黄历日程三种规格",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetVisualTheme.entries.forEach { option ->
                val selected = widgetTheme == option
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onWidgetThemeChange(option) },
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(option.previewColors().swatchColor)
                                .border(1.5.dp, Color(0xFFE6C98F), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            text = option.shortName,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onOpenWidgetGuide,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("open_widget_guide"),
            ) {
                Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("预览全部样式并添加")
            }
            OutlinedButton(
                onClick = onRequestPinWidget,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("pin_home_widget"),
            ) {
                Text("快添")
            }
        }
    }
}

@Composable
private fun PreferenceCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SavedBaziRow(
    saved: SavedBazi,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = AppLocalization.localizePersonLabel(saved.label, LocalAppLanguage.current),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${saved.birthDate}  ${"%02d:%02d".format(saved.birthHour, saved.birthMinute)}  ${saved.gender.displayName}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "删除收藏")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedElectionRow(
    saved: SavedElection,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val slot = saved.slot
    val gradeAccent = when (slot.grade) {
        ElectionGrade.PREFERRED -> MaterialTheme.colorScheme.secondary
        ElectionGrade.ALTERNATIVE -> MaterialTheme.colorScheme.primary
        ElectionGrade.INSUFFICIENT -> MaterialTheme.colorScheme.onSurfaceVariant
        ElectionGrade.REJECTED -> MaterialTheme.colorScheme.error
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(gradeAccent),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                    ) {
                        Text(
                            text = saved.effectiveTitle,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = gradeAccent.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = slot.grade.displayName,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = gradeAccent,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Text(
                    text = "${slot.start.toLocalDate()}  ${formatSavedElectionTimeRange(slot)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                GanzhiText(
                    text = "${slot.lunarText} · ${slot.pillars.joinToString(" ")}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = saved.participants.joinToString("、").ifBlank { "通用黄历" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.padding(end = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "删除择吉收藏",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatSavedElectionTimeRange(slot: ElectionSlot): String {
    fun clock(time: LocalDateTime) = time.format(DateTimeFormatter.ofPattern(if (time.second == 0) "HH:mm" else "HH:mm:ss"))
    val end = if (slot.endExclusive.toLocalDate() == slot.start.toLocalDate()) clock(slot.endExclusive) else "次日${clock(slot.endExclusive)}"
    return "${clock(slot.start)}—$end"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePicker(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = true)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                TimePicker(state = state)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(onClick = { onConfirm(state.hour, state.minute) }) { Text("确定") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    HuangliTheme {
        SettingsScreen(
            contentPadding = PaddingValues(),
            state = PersonalizationState(displayName = "观星人"),
            onDisplayNameChange = {},
            onDefaultGenderChange = {},
            onThemeChange = {},
            onLargeTextChange = {},
            onReminderChange = { _, _, _ -> },
            onDirectionWealthReminderChange = { _, _, _ -> },
            onOpenSavedBazi = {},
            onRemoveSavedBazi = {},
            onEditBirthProfile = {},
            onOpenPersonalBazi = {},
            onOpenPersonalElection = {},
            onOpenLife = {},
            onOpenCloudAccount = {},
            isCloudLoggedIn = true,
        )
    }
}
