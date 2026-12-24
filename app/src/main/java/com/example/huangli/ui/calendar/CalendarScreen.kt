package com.example.huangli.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.huangli.ui.i18n.EnDomainDictionaries
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.huangli.domain.model.AlmanacDaySummary
import com.example.huangli.domain.model.HolidayBadgeKind
import com.example.huangli.domain.model.RegionalHolidayEngine
import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.model.BaziChart
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.domain.model.LedgerCurrency
import com.example.huangli.domain.model.LedgerEntry
import com.example.huangli.ui.common.AnnualCalendarExportDialog
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.ui.HuangliUiState
import com.example.huangli.ui.common.BaziGlyphText
import com.example.huangli.ui.common.fiveElementColor
import com.example.huangli.ui.theme.HuangliTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    uiState: HuangliUiState,
    contentPadding: PaddingValues,
    onSelectDate: (LocalDate) -> Unit,
    onChangeMonth: (YearMonth) -> Unit,
    onOpenSelectedDay: () -> Unit,
    onOpenBazi: (Int, Int) -> Unit,
    onOpenElection: () -> Unit,
    baziCalculator: BaziCalculator,
    defaultGender: BaziGender,
    modifier: Modifier = Modifier,
    personalBazi: SavedBazi? = null,
    advancedUnlocked: Boolean = true,
    onRequireAccount: () -> Unit = {},
    noteDates: Set<LocalDate> = emptySet(),
    selectedDateNoteCount: Int = 0,
    onOpenNotesForSelectedDate: (addIfEmpty: Boolean) -> Unit = {},
    allNotes: List<CalendarNote> = emptyList(),
    ledgerEntries: List<LedgerEntry> = emptyList(),
    ledgerCurrency: LedgerCurrency = LedgerCurrency.CNY,
) {
    val currentTime = remember { LocalTime.now(CHINA_ZONE) }
    var birthHour by rememberSaveable { mutableIntStateOf(currentTime.hour) }
    var birthMinute by rememberSaveable { mutableIntStateOf(currentTime.minute) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showAnnualExportDialog by rememberSaveable { mutableStateOf(false) }
    val baziChart = remember(uiState.selectedDate, birthHour, birthMinute, defaultGender, baziCalculator) {
        baziCalculator.calculate(
            BaziRequest(uiState.selectedDate, birthHour, birthMinute, defaultGender),
        )
    }
    val fourStrikeTaboo = remember(personalBazi) {
        personalBazi?.let { saved ->
            runCatching {
                TraditionalPersonalRuleEngine.tabooBranch(
                    TraditionalPersonalRuleEngine.birthYearBranch(saved),
                )
            }.getOrNull()
        }
    }
    if (showAnnualExportDialog) {
        AnnualCalendarExportDialog(
            initialYear = uiState.visibleMonth.year,
            notes = allNotes,
            ledgerEntries = ledgerEntries,
            currency = ledgerCurrency,
            onDismiss = { showAnnualExportDialog = false },
        )
    }
    if (showTimePicker) {
        CalendarTimePicker(
            initialHour = birthHour,
            initialMinute = birthMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                birthHour = hour
                birthMinute = minute
                showTimePicker = false
            },
        )
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            end = 18.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "黄历月览",
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "快速选择日期，查看当天信息",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { showAnnualExportDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("年度打印", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = onOpenElection,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_election"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text("择吉日", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item {
            MonthHeader(
                month = uiState.visibleMonth,
                onPrevious = { onChangeMonth(uiState.visibleMonth.minusMonths(1)) },
                onNext = { onChangeMonth(uiState.visibleMonth.plusMonths(1)) },
            )
        }

        item {
            MonthGrid(
                month = uiState.visibleMonth,
                days = uiState.monthDays,
                selectedDate = uiState.selectedDate,
                fourStrikeTabooBranch = fourStrikeTaboo,
                noteDates = noteDates,
                onSelectDate = onSelectDate,
            )
        }

        item {
            SelectedDateCard(
                date = uiState.selectedDate,
                lunarText = uiState.selectedDay?.lunarDate?.displayText ?: "正在加载…",
                fourStrikeText = uiState.selectedDay?.takeIf { day ->
                    fourStrikeTaboo != null && (day.ganzhi.year.takeLast(1) == fourStrikeTaboo || day.ganzhi.day.takeLast(1) == fourStrikeTaboo)
                }?.let { day ->
                    when {
                        day.ganzhi.year.takeLast(1) == fourStrikeTaboo && day.ganzhi.day.takeLast(1) == fourStrikeTaboo -> "四击年 · 四击日"
                        day.ganzhi.day.takeLast(1) == fourStrikeTaboo -> "四击日"
                        else -> "四击年"
                    }
                },
                onOpen = onOpenSelectedDay,
                noteCount = selectedDateNoteCount,
                onOpenNotes = { onOpenNotesForSelectedDate(selectedDateNoteCount == 0) },
            )
        }

        item {
            if (advancedUnlocked) {
                CalendarBaziCard(
                    chart = baziChart,
                    onOpenTimePicker = { showTimePicker = true },
                    onOpen = { onOpenBazi(birthHour, birthMinute) },
                )
            } else {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("八字排盘", style = MaterialTheme.typography.titleLarge)
                        Text("注册或登录后，可按所选日期和精确时刻排盘。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onRequireAccount, modifier = Modifier.fillMaxWidth()) { Text("注册或登录后使用") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarBaziCard(
    chart: BaziChart,
    onOpenTimePicker: () -> Unit,
    onOpen: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "八字",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(text = "所选日期八字", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${chart.request.birthDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.SIMPLIFIED_CHINESE))} · ${"%02d:%02d".format(chart.request.birthHour, chart.request.birthMinute)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                chart.pillars.forEach { pillar ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(pillar.title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            BaziGlyphText(
                                text = pillar.heavenlyStem,
                                color = fiveElementColor(pillar.heavenlyStem),
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                            )
                            BaziGlyphText(
                                text = pillar.earthlyBranch,
                                color = fiveElementColor(pillar.earthlyBranch),
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                            )
                        }
                    }
                }
            }

            Button(onClick = onOpenTimePicker, modifier = Modifier.fillMaxWidth()) {
                Text("出生时刻：${"%02d:%02d".format(chart.request.birthHour, chart.request.birthMinute)} · 点击修改")
            }
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bazi_entry_button"),
            ) {
                Text("查看完整排盘")
            }
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上个月")
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = month.format(DateTimeFormatter.ofPattern("yyyy年 M月", Locale.SIMPLIFIED_CHINESE)),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "月历",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下个月")
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    days: List<AlmanacDaySummary>,
    selectedDate: LocalDate,
    fourStrikeTabooBranch: String?,
    noteDates: Set<LocalDate>,
    onSelectDate: (LocalDate) -> Unit,
) {
    val leadingEmptyCells = month.atDay(1).dayOfWeek.value - 1
    val cells: List<AlmanacDaySummary?> = List(leadingEmptyCells) { null } + monthCells(month, days)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                WEEK_LABELS.forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        color = if (label == "六" || label == "日") {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            cells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    week.forEach { summary ->
                        if (summary == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.78f),
                            )
                        } else {
                            CalendarDayCell(
                                summary = summary,
                                selected = summary.date == selectedDate,
                                today = summary.date == LocalDate.now(CHINA_ZONE),
                                fourStrike = fourStrikeTabooBranch != null &&
                                    (summary.dayBranch == fourStrikeTabooBranch || summary.yearBranch == fourStrikeTabooBranch),
                                hasNote = summary.date in noteDates,
                                onClick = { onSelectDate(summary.date) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.78f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 新月份一选中就先给出完整的公历日期格；轻量历法结果完成后再一次性补齐农历和日柱。
 * 传入上一个月的数据也会按日期过滤，避免切月瞬间显示错月内容。
 */
internal fun monthCells(month: YearMonth, loaded: List<AlmanacDaySummary>): List<AlmanacDaySummary> {
    val loadedByDate = loaded.asSequence()
        .filter { YearMonth.from(it.date) == month }
        .associateBy { it.date }
    return (1..month.lengthOfMonth()).map { day ->
        val date = month.atDay(day)
        loadedByDate[date] ?: AlmanacDaySummary(
            date = date,
            lunarDayText = "\u00A0",
            marker = null,
            dayStem = "\u00A0",
            dayBranch = "\u00A0",
        )
    }
}

@Composable
internal fun CalendarDayCell(
    summary: AlmanacDaySummary,
    selected: Boolean,
    today: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fourStrike: Boolean = false,
    hasNote: Boolean = false,
) {
    val dateFontSize = 18.sp
    val dateLineHeight = 20.sp
    val pillarFontSize = 11.sp
    val pillarLineHeight = 12.sp
    val lunarFontSize = 9.sp
    val lunarLineHeight = 12.sp
    val density = LocalDensity.current
    val badgeHeight = with(density) { 10.sp.toDp() } + 4.dp
    // 高度直接跟当前字体联动；以后再调大日期或干支，也不会挤掉最下面的农历。
    val mainRowHeight = maxOf(
        with(density) { dateLineHeight.toDp() },
        with(density) { pillarLineHeight.toDp() } * 2,
    ) + 2.dp
    val lunarRowHeight = with(density) { lunarLineHeight.toDp() } + 2.dp
    val minimumHeight = badgeHeight + mainRowHeight + lunarRowHeight + 8.dp
    val activeLang = LocalAppLanguage.current
    val regionalInfo = remember(summary.date, activeLang) {
        RegionalHolidayEngine.resolve(summary.date, activeLang)
    }
    val shape = RoundedCornerShape(13.dp)
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else if (regionalInfo.badgeKind == HolidayBadgeKind.STATUTORY_REST) {
        Color(0xFF1F9D63).copy(alpha = 0.08f)
    } else if (regionalInfo.badgeKind == HolidayBadgeKind.MAKEUP_WORKDAY) {
        Color(0xFFD97706).copy(alpha = 0.09f)
    } else {
        Color.Transparent
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else if (regionalInfo.isRestDay) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val todayBorder = when {
        selected -> Modifier.border(BorderStroke(2.dp, MaterialTheme.colorScheme.primary), shape)
        today -> Modifier.border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary), shape)
        else -> Modifier
    }

    Box(
        modifier = modifier
            .height(minimumHeight.coerceAtLeast(56.dp))
            .clip(shape)
            .then(todayBorder)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Row(Modifier.fillMaxWidth().height(badgeHeight), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                regionalInfo.badgeText?.let { restOrWork ->
                    val isWork = regionalInfo.isMakeupWorkday
                    val badgeBg = if (isWork) Color(0xFFD97706) else Color(0xFF1F9D63)
                    Surface(
                        modifier = Modifier.height(badgeHeight).testTag("calendar_holiday_${summary.date}"),
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = if (restOrWork.length > 1) 3.dp else 2.5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = restOrWork,
                                color = Color.White,
                                fontSize = if (restOrWork.length > 1) 7.sp else 8.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
                summary.marker?.let { marker ->
                    Surface(
                        modifier = Modifier.size(badgeHeight).testTag("calendar_marker_${summary.date}"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (selected) 0.16f else 0.10f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(marker, color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, lineHeight = 10.sp)
                        }
                    }
                }
                if (fourStrike) {
                    Surface(
                        modifier = Modifier.size(badgeHeight).testTag("calendar_four_strike_${summary.date}"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("击", color = MaterialTheme.colorScheme.error, fontSize = 8.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (hasNote) {
                    Surface(
                        modifier = Modifier.size(badgeHeight).testTag("calendar_note_${summary.date}"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("记", color = MaterialTheme.colorScheme.tertiary, fontSize = 8.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            // “日期＋日柱＋农历”整体向上借用节气标记下方的空白，不再单独挤压农历。
            Column(
                modifier = Modifier.offset(y = (-6).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.height(mainRowHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = summary.date.dayOfMonth.toString(),
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = dateFontSize,
                        lineHeight = dateLineHeight,
                    )
                    // 11sp 汉字实际字面会略宽于 10dp，最右列尤其容易被单元格边缘裁掉。
                    Column(
                        Modifier.width(14.dp).testTag("calendar_pillar_${summary.date}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BaziGlyphText(
                            text = summary.dayStem,
                            color = fiveElementColor(summary.dayStem),
                            fontWeight = FontWeight.Bold,
                            fontSize = pillarFontSize,
                            lineHeight = pillarLineHeight,
                        )
                        BaziGlyphText(
                            text = summary.dayBranch,
                            color = fiveElementColor(summary.dayBranch),
                            fontWeight = FontWeight.Bold,
                            fontSize = pillarFontSize,
                            lineHeight = pillarLineHeight,
                        )
                    }
                }
                Text(
                    text = if (LocalAppLanguage.current == ResolvedLanguage.EN) (EnDomainDictionaries.SOLAR_TERMS_SHORT[summary.lunarDayText] ?: summary.lunarDayText) else summary.lunarDayText,
                    modifier = Modifier.height(lunarRowHeight),
                    color = contentColor.copy(alpha = 0.68f),
                    fontSize = lunarFontSize,
                    lineHeight = lunarLineHeight,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SelectedDateCard(
    date: LocalDate,
    lunarText: String,
    fourStrikeText: String? = null,
    onOpen: () -> Unit,
    noteCount: Int = 0,
    onOpenNotes: () -> Unit = {},
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    val activeLang = LocalAppLanguage.current
                    val regionalInfo = remember(date, activeLang) {
                        RegionalHolidayEngine.resolve(date, activeLang)
                    }
                    Text(
                        text = date.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.SIMPLIFIED_CHINESE)),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = lunarText,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    regionalInfo.statusSummary?.let { summaryText ->
                        val pillColor = when (regionalInfo.badgeKind) {
                            HolidayBadgeKind.STATUTORY_REST -> Color(0xFF1F9D63)
                            HolidayBadgeKind.MAKEUP_WORKDAY -> Color(0xFFB45309)
                            HolidayBadgeKind.MEMORIAL -> Color(0xFF4B5563)
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Text(
                            text = summaryText,
                            color = pillColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }
                    if (regionalInfo.memorialName != null && regionalInfo.badgeKind != HolidayBadgeKind.MEMORIAL) {
                        Text(
                            text = "哀悼纪念 · ${regionalInfo.memorialName}",
                            color = Color(0xFF4B5563),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                        )
                    }
                    fourStrikeText?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    if (noteCount > 0) {
                        Text("已有${noteCount}条记事", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenNotes, modifier = Modifier.weight(1f)) {
                    Text(if (noteCount > 0) "查看记事" else "添加记事")
                }
                Button(onClick = onOpen, modifier = Modifier.weight(1f)) { Text("查看当日") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarTimePicker(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("选择出生时刻", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                TimePicker(state = state)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(onClick = { onConfirm(state.hour, state.minute) }) { Text("确定") }
                }
            }
        }
    }
}

private val WEEK_LABELS = listOf("一", "二", "三", "四", "五", "六", "日")
private val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarScreenPreview() {
    val month = YearMonth.of(2026, 9)
    HuangliTheme {
        CalendarScreen(
            uiState = HuangliUiState(
                selectedDate = LocalDate.of(2026, 9, 4),
                visibleMonth = month,
                monthDays = (1..month.lengthOfMonth()).map { day ->
                    AlmanacDaySummary(
                        month.atDay(day),
                        "初${day.coerceAtMost(9)}",
                        null,
                        "甲乙丙丁戊己庚辛壬癸"[(day - 1) % 10].toString(),
                        "子丑寅卯辰巳午未申酉戌亥"[(day - 1) % 12].toString(),
                    )
                },
                isLoading = false,
            ),
            contentPadding = PaddingValues(),
            onSelectDate = {},
            onChangeMonth = {},
            onOpenSelectedDay = {},
            onOpenBazi = { _, _ -> },
            onOpenElection = {},
            baziCalculator = com.example.huangli.data.real.TymeBaziCalculator(),
            defaultGender = BaziGender.MALE,
        )
    }
}
