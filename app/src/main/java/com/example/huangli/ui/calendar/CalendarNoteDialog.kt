package com.example.huangli.ui.calendar

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.BirthCalendarType
import com.example.huangli.domain.model.BirthDateInput
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.NoteBatchGenerator
import com.example.huangli.domain.model.NoteRepeatMode
import com.example.huangli.reminder.ReminderScheduler
import com.example.huangli.ui.i18n.I18nText as Text
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalendarNoteEditorDialog(
    date: LocalDate,
    initialNote: CalendarNote? = null,
    defaultRepeatMode: NoteRepeatMode = NoteRepeatMode.NONE,
    onDismiss: () -> Unit,
    onSaveBatch: (List<CalendarNote>) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDeleteSeries: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val localZone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(localZone) }
    var targetDate by remember(initialNote, date) { mutableStateOf(initialNote?.date ?: date) }
    var monthlyDay by remember(initialNote, date) { mutableIntStateOf((initialNote?.date ?: date).dayOfMonth) }
    val initLunar = remember(initialNote, date) {
        runCatching { BirthProfileCalendar.fromSolar(initialNote?.date ?: date, BirthCalendarType.LUNAR) }
            .getOrElse { BirthDateInput(BirthCalendarType.LUNAR, date.year, 1, 1, false) }
    }
    var useLunarDate by remember(initialNote) {
        mutableStateOf(initialNote?.repeatRuleLabel?.contains("农历") == true)
    }
    var lunarYear by remember(initialNote, date) { mutableIntStateOf(initLunar.year) }
    var lunarSignedMonth by remember(initialNote, date) {
        mutableIntStateOf(if (initLunar.isLeapMonth) -initLunar.month else initLunar.month)
    }
    var lunarDay by remember(initialNote, date) { mutableIntStateOf(initLunar.day) }

    fun syncLunarFromSolar(solar: LocalDate) {
        runCatching { BirthProfileCalendar.fromSolar(solar, BirthCalendarType.LUNAR) }.getOrNull()?.let { l ->
            lunarYear = l.year
            lunarSignedMonth = if (l.isLeapMonth) -l.month else l.month
            lunarDay = l.day
        }
    }

    fun applyLunarSelection(newYear: Int, newSignedMonth: Int, newDay: Int) {
        val validMonths = runCatching { BirthProfileCalendar.months(BirthCalendarType.LUNAR, newYear) }
            .getOrElse { (1..12).toList() }
        val safeMonth = if (newSignedMonth in validMonths) {
            newSignedMonth
        } else {
            val absM = kotlin.math.abs(newSignedMonth)
            if (absM in validMonths) absM else validMonths.first()
        }
        val maxDay = runCatching { BirthProfileCalendar.dayCount(BirthCalendarType.LUNAR, newYear, safeMonth) }
            .getOrDefault(29)
        val safeDay = newDay.coerceIn(1, maxDay)
        lunarYear = newYear
        lunarSignedMonth = safeMonth
        lunarDay = safeDay
        val input = BirthDateInput(
            calendar = BirthCalendarType.LUNAR,
            year = newYear,
            month = kotlin.math.abs(safeMonth),
            day = safeDay,
            isLeapMonth = safeMonth < 0,
        )
        runCatching { BirthProfileCalendar.toSolar(input) }.getOrNull()?.let { resolved ->
            targetDate = resolved
            monthlyDay = resolved.dayOfMonth
        }
    }

    val defaultTime = remember(initialNote, date) {
        val existingEpoch = initialNote?.reminderAtEpochMillis
        if (existingEpoch != null) {
            Instant.ofEpochMilli(existingEpoch).atZone(localZone).toLocalTime()
        } else if (date == today) {
            LocalTime.now(localZone).plusHours(1).withMinute(0)
        } else {
            LocalTime.of(9, 0)
        }
    }

    var title by remember(initialNote) { mutableStateOf(initialNote?.title.orEmpty()) }
    var content by remember(initialNote) { mutableStateOf(initialNote?.content.orEmpty()) }
    var tag by remember(initialNote) { mutableStateOf(initialNote?.tag ?: "日常") }
    var isPinned by remember(initialNote) { mutableStateOf(initialNote?.isPinned ?: false) }
    var reminderEnabled by remember(initialNote) { mutableStateOf(initialNote?.reminderAtEpochMillis != null) }
    var reminderHour by remember(initialNote) { mutableIntStateOf(defaultTime.hour) }
    var reminderMinute by remember(initialNote) { mutableIntStateOf(defaultTime.minute) }

    // Batch / Recurring state (available when creating notes)
    var repeatMode by remember(initialNote, defaultRepeatMode) {
        mutableStateOf(if (initialNote == null) defaultRepeatMode else NoteRepeatMode.NONE)
    }
    var repeatCount by remember(initialNote) { mutableIntStateOf(12) }

    var showTimePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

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

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsAllowed = ReminderScheduler.areNotificationsEnabled(context)
        reminderEnabled = granted && notificationsAllowed
        if (!reminderEnabled) {
            error = "未获得通知权限，请先开启系统通知或仅保存普通记事。"
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = targetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            targetDate = picked
                            monthlyDay = picked.dayOfMonth
                            syncLunarFromSolar(picked)
                        }
                        showDatePicker = false
                    },
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        NoteTimePickerDialog(
            hour = reminderHour,
            minute = reminderMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                reminderHour = hour
                reminderMinute = minute
                error = null
                showTimePicker = false
            },
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (initialNote == null) "添加日历记事" else "编辑日历记事",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (onDelete != null && initialNote?.seriesId == null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) {
                            Text("删除")
                        }
                    }
                }

                if (initialNote?.seriesId != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "周期记事 · ${initialNote.repeatRuleLabel.ifBlank { "批量系列" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (onDelete != null) {
                                    TextButton(
                                        onClick = onDelete,
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    ) {
                                        Text("仅删本次")
                                    }
                                }
                                if (onDeleteSeries != null) {
                                    TextButton(
                                        onClick = onDeleteSeries,
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    ) {
                                        Text("删整组")
                                    }
                                }
                            }
                        }
                    }
                }

                // Calendar Mode Switch: Solar (公历) vs Lunar (农历)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "记事历法",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FilterChip(
                        selected = !useLunarDate,
                        onClick = { useLunarDate = false },
                        label = { Text("按公历") },
                    )
                    FilterChip(
                        selected = useLunarDate,
                        onClick = {
                            syncLunarFromSolar(targetDate)
                            useLunarDate = true
                        },
                        label = { Text("按农历") },
                    )
                }

                if (!useLunarDate) {
                    // Quick Solar Date Row (never wraps vertically in English or large text)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NoteQuickDatePill(
                            selected = targetDate == today,
                            label = "今天",
                            onClick = {
                                targetDate = today
                                monthlyDay = today.dayOfMonth
                                syncLunarFromSolar(today)
                            },
                        )
                        NoteQuickDatePill(
                            selected = targetDate == today.plusDays(1),
                            label = "明天",
                            onClick = {
                                val tmr = today.plusDays(1)
                                targetDate = tmr
                                monthlyDay = tmr.dayOfMonth
                                syncLunarFromSolar(tmr)
                            },
                        )
                        NoteQuickDatePill(
                            selected = targetDate != today && targetDate != today.plusDays(1),
                            label = targetDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日")),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            onClick = { showDatePicker = true },
                        )
                    }
                    Text(
                        text = "对应：${NoteBatchGenerator.formatLunarShort(targetDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    // Inline Lunar Date Picker
                    val lunarMonths = remember(lunarYear) {
                        runCatching { BirthProfileCalendar.months(BirthCalendarType.LUNAR, lunarYear) }
                            .getOrElse { (1..12).toList() }
                    }
                    val lunarDayCount = remember(lunarYear, lunarSignedMonth) {
                        runCatching { BirthProfileCalendar.dayCount(BirthCalendarType.LUNAR, lunarYear, lunarSignedMonth) }
                            .getOrDefault(29)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                IconButton(
                                    onClick = { if (lunarYear > 1950) applyLunarSelection(lunarYear - 1, lunarSignedMonth, lunarDay) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上一年", modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = "农历 ${lunarYear} 年",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                IconButton(
                                    onClick = { if (lunarYear < 2099) applyLunarSelection(lunarYear + 1, lunarSignedMonth, lunarDay) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下一年", modifier = Modifier.size(18.dp))
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(lunarMonths) { sm ->
                                    FilterChip(
                                        selected = lunarSignedMonth == sm,
                                        onClick = { applyLunarSelection(lunarYear, sm, lunarDay) },
                                        label = { Text(BirthProfileCalendar.monthLabel(BirthCalendarType.LUNAR, sm)) },
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items((1..lunarDayCount).toList()) { d ->
                                    FilterChip(
                                        selected = lunarDay == d,
                                        onClick = { applyLunarSelection(lunarYear, lunarSignedMonth, d) },
                                        label = { Text(BirthProfileCalendar.dayLabel(BirthCalendarType.LUNAR, d)) },
                                    )
                                }
                            }

                            Text(
                                text = "已选：农历${lunarYear}年${BirthProfileCalendar.monthLabel(BirthCalendarType.LUNAR, lunarSignedMonth)}${BirthProfileCalendar.dayLabel(BirthCalendarType.LUNAR, lunarDay)} → 公历 ${targetDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Recurring / Batch Setup (shown when creating new notes)
                if (initialNote == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.EventRepeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("周期批量设置", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            NoteRepeatMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = repeatMode == mode,
                                    onClick = {
                                        repeatMode = mode
                                        repeatCount = when (mode) {
                                            NoteRepeatMode.NONE -> 1
                                            NoteRepeatMode.MONTHLY -> 12
                                            NoteRepeatMode.WEEKLY -> 12
                                            NoteRepeatMode.DAILY -> 7
                                            NoteRepeatMode.YEARLY -> 5
                                            NoteRepeatMode.LUNAR_YEARLY -> 5
                                            NoteRepeatMode.LUNAR_MONTHLY -> 12
                                        }
                                    },
                                    label = { Text(mode.displayName) },
                                )
                            }
                        }

                        if (repeatMode == NoteRepeatMode.MONTHLY) {
                            Text(
                                text = "选择每月固定几号（小月无该日时自动取月末）",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val dayListState = rememberLazyListState(initialFirstVisibleItemIndex = (monthlyDay - 3).coerceAtLeast(0))
                            LaunchedEffect(monthlyDay) {
                                dayListState.animateScrollToItem((monthlyDay - 3).coerceAtLeast(0))
                            }
                            LazyRow(
                                state = dayListState,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                            ) {
                                items((1..31).toList()) { d ->
                                    FilterChip(
                                        selected = monthlyDay == d,
                                        onClick = { monthlyDay = d },
                                        label = { Text("${d}日") },
                                    )
                                }
                            }
                        }

                        if (repeatMode != NoteRepeatMode.NONE) {
                            val countOptions = when (repeatMode) {
                                NoteRepeatMode.MONTHLY -> listOf(3 to "3个月", 6 to "6个月", 12 to "12个月", 24 to "24个月", 36 to "36个月")
                                NoteRepeatMode.WEEKLY -> listOf(4 to "4周", 8 to "8周", 12 to "12周", 26 to "26周", 52 to "52周")
                                NoteRepeatMode.DAILY -> listOf(7 to "7天", 14 to "14天", 30 to "30天", 60 to "60天")
                                NoteRepeatMode.YEARLY -> listOf(3 to "3年", 5 to "5年", 10 to "10年")
                                NoteRepeatMode.LUNAR_YEARLY -> listOf(3 to "3年", 5 to "5年", 10 to "10年", 20 to "20年")
                                NoteRepeatMode.LUNAR_MONTHLY -> listOf(3 to "3个月", 6 to "6个月", 12 to "12个月", 24 to "24个月")
                                NoteRepeatMode.NONE -> emptyList()
                            }
                            Text(
                                text = "批量生成期数",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                countOptions.forEach { (cnt, label) ->
                                    FilterChip(
                                        selected = repeatCount == cnt,
                                        onClick = { repeatCount = cnt },
                                        label = { Text(label) },
                                    )
                                }
                            }

                            val previewDates = remember(targetDate, repeatMode, repeatCount, monthlyDay) {
                                NoteBatchGenerator.generateDates(targetDate, repeatMode, repeatCount, monthlyDay)
                            }
                            val ruleLabel = remember(targetDate, repeatMode, monthlyDay) {
                                NoteBatchGenerator.buildRuleLabel(repeatMode, targetDate, monthlyDay)
                            }
                            if (previewDates.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "将按「$ruleLabel」自动生成 ${previewDates.size} 条记事（${previewDates.first()} 至 ${previewDates.last()}）",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(40); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
                    label = { Text("标题") },
                    placeholder = { Text("例如：提交合同、还房贷、交水电、家人生日") },
                    singleLine = true,
                )

                Text("分类标签", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PRESET_NOTE_TAGS.forEach { preset ->
                        FilterChip(
                            selected = tag == preset,
                            onClick = { tag = preset },
                            label = { Text(preset) },
                        )
                    }
                }
                OutlinedTextField(
                    value = if (tag in PRESET_NOTE_TAGS) "" else tag,
                    onValueChange = { next ->
                        tag = next.take(12).ifBlank { PRESET_NOTE_TAGS.first() }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("自定义标签") },
                    placeholder = { Text("输入新标签可替换上方选中项", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it.take(300) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("备注详情（选填）") },
                    minLines = 2,
                    maxLines = 4,
                )

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.PushPin, null, tint = MaterialTheme.colorScheme.secondary)
                    Text("重要置顶", Modifier.padding(start = 10.dp).weight(1f))
                    Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                    Text("到时间提醒", Modifier.padding(start = 10.dp).weight(1f))
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                reminderEnabled = false
                            } else if (ReminderScheduler.areNotificationsEnabled(context)) {
                                reminderEnabled = true
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ReminderScheduler.openNotificationSettings(context)
                            }
                        },
                    )
                }
                if (reminderEnabled) {
                    OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("提醒时间  ${"%02d:%02d".format(reminderHour, reminderMinute)}")
                    }
                    if (!exactAlarmsAllowed) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "建议开启“闹钟和提醒”精准权限，避免手机锁屏延迟提醒。",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                TextButton(onClick = { ReminderScheduler.openExactAlarmSettings(context) }) {
                                    Text("去开启")
                                }
                            }
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            if (cleanTitle.isBlank()) {
                                error = "请填写记事标题。"
                                return@Button
                            }
                            val now = System.currentTimeMillis()
                            if (initialNote != null || repeatMode == NoteRepeatMode.NONE) {
                                val singleReminderAt = if (reminderEnabled) {
                                    ReminderScheduler.computeNoteReminderMillis(targetDate, reminderHour, reminderMinute, localZone)
                                } else null
                                val reminderChanged = singleReminderAt != initialNote?.reminderAtEpochMillis
                                if (singleReminderAt != null && reminderChanged && singleReminderAt <= now) {
                                    error = "提醒时间已经过去，请重新选择。"
                                    return@Button
                                }
                                onSaveBatch(
                                    listOf(
                                        CalendarNote(
                                            id = initialNote?.id ?: UUID.randomUUID().toString(),
                                            date = targetDate,
                                            title = cleanTitle,
                                            content = content.trim(),
                                            tag = tag.trim().ifBlank { "日常" },
                                            reminderAtEpochMillis = singleReminderAt,
                                            isCompleted = initialNote?.isCompleted ?: false,
                                            isPinned = isPinned,
                                            seriesId = initialNote?.seriesId,
                                            repeatRuleLabel = if (useLunarDate && initialNote?.seriesId == null) {
                                                NoteBatchGenerator.formatLunarShort(targetDate)
                                            } else {
                                                initialNote?.repeatRuleLabel.orEmpty()
                                            },
                                            createdAtEpochMillis = initialNote?.createdAtEpochMillis ?: now,
                                        ),
                                    ),
                                )
                            } else {
                                val dates = NoteBatchGenerator.generateDates(targetDate, repeatMode, repeatCount, monthlyDay)
                                val seriesId = UUID.randomUUID().toString()
                                val ruleLabel = NoteBatchGenerator.buildRuleLabel(repeatMode, targetDate, monthlyDay)
                                val cleanContent = content.trim()
                                val cleanTag = tag.trim().ifBlank { "日常" }
                                val batch = dates.mapIndexed { idx, occDate ->
                                    val rawRemind = if (reminderEnabled) {
                                        ReminderScheduler.computeNoteReminderMillis(occDate, reminderHour, reminderMinute, localZone)
                                    } else null
                                    CalendarNote(
                                        id = UUID.randomUUID().toString(),
                                        date = occDate,
                                        title = cleanTitle,
                                        content = cleanContent,
                                        tag = cleanTag,
                                        reminderAtEpochMillis = rawRemind?.takeIf { it > now },
                                        isCompleted = false,
                                        isPinned = isPinned,
                                        seriesId = seriesId,
                                        repeatRuleLabel = ruleLabel,
                                        createdAtEpochMillis = now + idx,
                                    )
                                }
                                onSaveBatch(batch)
                            }
                        },
                    ) { Text("保存") }
                }
            }
        }
    }
}

@Composable
fun CalendarNotesCard(
    notes: List<CalendarNote>,
    onAddClick: () -> Unit,
    onEditNote: (CalendarNote) -> Unit,
    onToggleComplete: (CalendarNote) -> Unit,
    onDelete: (CalendarNote) -> Unit,
    titleText: String = "当日记事",
) {
    val sorted = remember(notes) {
        notes.sortedWith(
            compareBy<CalendarNote> { it.isCompleted }
                .thenByDescending { it.isPinned }
                .thenBy { it.reminderAtEpochMillis ?: Long.MAX_VALUE }
                .thenBy { it.createdAtEpochMillis },
        )
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(titleText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onAddClick) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("添加记事", modifier = Modifier.padding(start = 4.dp))
                }
            }

            if (sorted.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAddClick),
                ) {
                    Text(
                        text = "当天还没有记事，点击快速记录待办、纪念日或每月固定事项。",
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                sorted.forEach { note ->
                    NoteItemRow(
                        note = note,
                        showDateBadge = false,
                        onClick = { onEditNote(note) },
                        onToggleComplete = { onToggleComplete(note) },
                        onDelete = { onDelete(note) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun UpcomingNotesSection(
    allNotes: List<CalendarNote>,
    onJumpToDate: (LocalDate) -> Unit,
    onEditNote: (CalendarNote) -> Unit,
    onToggleComplete: (CalendarNote) -> Unit,
    onDelete: (CalendarNote) -> Unit,
) {
    if (allNotes.isEmpty()) return
    val localZone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(localZone) }
    var viewAll by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    val displayed = remember(allNotes, viewAll, query, today) {
        val q = query.trim().lowercase()
        val base = if (viewAll) {
            allNotes.sortedWith(
                compareBy<CalendarNote> { it.isCompleted }
                    .thenByDescending { it.isPinned }
                    .thenBy { it.date },
            )
        } else {
            // For recurring series in "Upcoming", show only the earliest pending occurrence per series
            val seenSeries = hashSetOf<String>()
            allNotes
                .filter { !it.isCompleted && !it.date.isBefore(today.minusDays(1)) }
                .sortedBy { it.date }
                .filter { note ->
                    val sid = note.seriesId
                    sid == null || seenSeries.add(sid)
                }
                .sortedWith(
                    compareByDescending<CalendarNote> { it.isPinned }
                        .thenBy { it.date }
                        .thenBy { it.reminderAtEpochMillis ?: Long.MAX_VALUE },
                )
        }
        if (q.isEmpty()) base else base.filter {
            it.title.lowercase().contains(q) ||
                it.tag.lowercase().contains(q) ||
                it.content.lowercase().contains(q) ||
                it.repeatRuleLabel.lowercase().contains(q)
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("日程与记事总览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !viewAll,
                        onClick = { viewAll = false },
                        label = { Text("近期未完") },
                    )
                    FilterChip(
                        selected = viewAll,
                        onClick = { viewAll = true },
                        label = { Text("全部记事") },
                    )
                }
            }

            if (viewAll || allNotes.size >= 4) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(30) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索记事标题、标签或内容") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "清除")
                            }
                        }
                    } else null,
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                )
            }

            if (displayed.isEmpty()) {
                Text(
                    text = if (viewAll) "未找到匹配的记事。" else "近期没有待完成的记事安排。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                displayed.take(20).forEach { note ->
                    NoteItemRow(
                        note = note,
                        showDateBadge = true,
                        today = today,
                        onClick = {
                            onJumpToDate(note.date)
                            onEditNote(note)
                        },
                        onToggleComplete = { onToggleComplete(note) },
                        onDelete = { onDelete(note) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteItemRow(
    note: CalendarNote,
    showDateBadge: Boolean,
    today: LocalDate = LocalDate.now(),
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
) {
    val localZone = remember { ZoneId.systemDefault() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (note.isPinned && !note.isCompleted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onToggleComplete, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (note.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (note.isCompleted) "标记未完成" else "标记已完成",
                    tint = if (note.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                )
            }
            Column(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (note.isPinned && !note.isCompleted) {
                        Text("★", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    androidx.compose.material3.Text(
                        text = note.title,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (note.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (note.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("#${note.tag}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    if (note.repeatRuleLabel.isNotBlank()) {
                        Text(
                            text = "↻ ${note.repeatRuleLabel}",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    if (showDateBadge) {
                        val delta = ChronoUnit.DAYS.between(today, note.date)
                        val countdown = when {
                            delta == 0L -> "今天"
                            delta == 1L -> "明天"
                            delta == -1L -> "昨天"
                            delta in 2..90 -> "${delta}天后"
                            else -> note.date.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                        }
                        Text(
                            text = "${note.date.format(DateTimeFormatter.ofPattern("M月d日"))} · $countdown",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    note.reminderAtEpochMillis?.let { epoch ->
                        val time = Instant.ofEpochMilli(epoch).atZone(localZone).toLocalTime()
                        Text("提醒 ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (note.content.isNotBlank()) {
                    androidx.compose.material3.Text(
                        text = note.content,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "删除记事", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteTimePickerDialog(hour: Int, minute: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("选择提醒时间", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                TimePicker(state)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(onClick = { onConfirm(state.hour, state.minute) }) { Text("确定") }
                }
            }
        }
    }
}

@Composable
private fun NoteQuickDatePill(
    selected: Boolean,
    label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private val PRESET_NOTE_TAGS = listOf("日常", "工作", "重要", "纪念日", "生日", "出行", "缴费", "家庭")
