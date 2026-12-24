package com.example.huangli.ui.bazi

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import com.example.huangli.domain.model.BaziEncyclopedia
import com.example.huangli.domain.model.EncyclopediaEntry
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.EnDomainDictionaries
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.huangli.data.real.TymeBaziCalculator
import com.example.huangli.data.real.FortuneSelectionLocator
import com.example.huangli.data.real.BaziBalanceCalculator
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.domain.model.AnnualFortune
import com.example.huangli.domain.model.BaziChart
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.domain.model.BaziPillar
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.BaziShensha
import com.example.huangli.domain.model.DailyFortune
import com.example.huangli.domain.model.DecadeFortunePeriod
import com.example.huangli.domain.model.DayMasterStrengthResult
import com.example.huangli.domain.model.FortuneSelectionChart
import com.example.huangli.domain.model.MonthlyFortune
import com.example.huangli.domain.model.ShenshaNature
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.ui.common.BaziGlyphText
import com.example.huangli.ui.common.GanzhiText
import com.example.huangli.ui.common.fiveElementColor
import com.example.huangli.ui.theme.HuangliTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BaziScreen(
    initialDate: LocalDate,
    initialHour: Int,
    initialMinute: Int,
    initialGender: BaziGender,
    calculator: BaziCalculator,
    contentPadding: PaddingValues,
    isFavorite: (BaziRequest) -> Boolean,
    onToggleFavorite: (BaziRequest) -> Unit,
    onChartUsed: (BaziRequest) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    personalBazi: SavedBazi? = null,
    onOpenLife: (BaziRequest) -> Unit = {},
) {
    var birthEpochDay by rememberSaveable(initialDate) { mutableLongStateOf(initialDate.toEpochDay()) }
    var birthHour by rememberSaveable(initialHour) { mutableIntStateOf(initialHour) }
    var birthMinute by rememberSaveable(initialMinute) { mutableIntStateOf(initialMinute) }
    var genderName by rememberSaveable(initialGender) { mutableStateOf(initialGender.name) }
    var showFullGuidance by rememberSaveable(birthEpochDay, birthHour, birthMinute, genderName) { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var selectedShensha by remember { mutableStateOf<BaziShensha?>(null) }
    var selectedBaziEntry by remember { mutableStateOf<EncyclopediaEntry?>(null) }
    var locateCurrentToken by rememberSaveable { mutableIntStateOf(0) }

    // 从“我的排盘”或其他带参数入口重新进入时，路由资料必须覆盖旧页面的保存状态。
    LaunchedEffect(initialDate, initialHour, initialMinute, initialGender) {
        val routeChanged = birthEpochDay != initialDate.toEpochDay() || birthHour != initialHour ||
            birthMinute != initialMinute || genderName != initialGender.name
        if (routeChanged) {
            birthEpochDay = initialDate.toEpochDay()
            birthHour = initialHour
            birthMinute = initialMinute
            genderName = initialGender.name
            locateCurrentToken += 1
        }
    }

    val birthDate = LocalDate.ofEpochDay(birthEpochDay)
    val gender = BaziGender.valueOf(genderName)
    val chart = remember(birthEpochDay, birthHour, birthMinute, genderName, calculator) {
        calculator.calculate(BaziRequest(birthDate, birthHour, birthMinute, gender))
    }
    LaunchedEffect(chart.request) {
        onChartUsed(chart.request)
    }

    if (showDatePicker) {
        BirthDatePicker(
            initialDate = birthDate,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                birthEpochDay = it.toEpochDay()
                showDatePicker = false
            },
        )
    }
    if (showTimePicker) {
        BirthTimePicker(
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
    selectedShensha?.let { shensha ->
        ShenshaDialog(shensha = shensha, onDismiss = { selectedShensha = null })
    }
    selectedBaziEntry?.let { entry ->
        BaziEncyclopediaDialog(rawEntry = entry, onDismiss = { selectedBaziEntry = null })
    }
    if (showFullGuidance) {
        FullGuidanceSheet(chart, onDismiss = { showFullGuidance = false }, onOpenLife = { showFullGuidance = false; onOpenLife(chart.request) })
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 14.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            end = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            BaziHeader(
                favorite = isFavorite(chart.request),
                onToggleFavorite = { onToggleFavorite(chart.request) },
                onBack = onBack,
            )
        }
        item {
            BaziInputCard(
                birthDate = birthDate,
                birthHour = birthHour,
                birthMinute = birthMinute,
                gender = gender,
                onOpenDatePicker = { showDatePicker = true },
                onOpenTimePicker = { showTimePicker = true },
                onGenderSelected = { genderName = it.name },
            )
        }
        if (personalBazi != null) item {
            OutlinedButton(onClick = {
                birthEpochDay = LocalDate.parse(personalBazi.birthDate).toEpochDay()
                birthHour = personalBazi.birthHour
                birthMinute = personalBazi.birthMinute
                genderName = personalBazi.gender.name
                locateCurrentToken += 1
            }, modifier = Modifier.fillMaxWidth()) {
                Text("调用我的出生资料 · ${personalBazi.birthDate}")
            }
        }
        item { ChartSummary(chart, onDayMasterClick = { selectedBaziEntry = BaziEncyclopedia.explainStem(chart.dayMaster) }) }
        item { BaziChartTable(chart, onShenshaClick = { selectedShensha = it }, onEntryClick = { selectedBaziEntry = it }) }
        item { KeyInfoCard(chart, onViewFullGuidance = { showFullGuidance = true }, onEntryClick = { selectedBaziEntry = it }) }
        item { PaipanWebPromoCard() }
        item { BoneWeightCard(chart, onEntryClick = { selectedBaziEntry = it }) }
        item { LuckCycleCard(chart, calculator, locateCurrentToken) }
    }
}

@Composable
private fun BaziHeader(favorite: Boolean, onToggleFavorite: () -> Unit, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回日历")
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("八字排盘", style = MaterialTheme.typography.headlineMedium)
            Text("四柱 · 称骨 · 大运流年", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = if (favorite) "取消收藏" else "收藏排盘",
                tint = if (favorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BaziInputCard(
    birthDate: LocalDate,
    birthHour: Int,
    birthMinute: Int,
    gender: BaziGender,
    onOpenDatePicker: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onGenderSelected: (BaziGender) -> Unit,
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("出生信息", style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenDatePicker, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        birthDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.SIMPLIFIED_CHINESE)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(onClick = onOpenTimePicker) {
                    Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("%02d:%02d".format(birthHour, birthMinute))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("性别", color = MaterialTheme.colorScheme.onSurfaceVariant)
                BaziGender.entries.forEach { option ->
                    FilterChip(
                        selected = gender == option,
                        onClick = { onGenderSelected(option) },
                        label = { Text(option.displayName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartSummary(chart: BaziChart, onDayMasterClick: (() -> Unit)? = null) {
    Surface(
        modifier = if (onDayMasterClick != null) Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(onClick = onDayMasterClick) else Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val dayMasterColor = fiveElementColor(chart.dayMaster)
            val isEnDm = LocalAppLanguage.current == ResolvedLanguage.EN
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, dayMasterColor),
            ) {
                Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                    BaziGlyphText(
                        chart.dayMaster,
                        color = dayMasterColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                GanzhiText(
                    text = if (isEnDm) "Day Master · ${chart.dayMaster}" else "日主 · ${chart.dayMaster}",
                    style = MaterialTheme.typography.titleMedium,
                    preserveGanzhiInEnglish = true,
                )
                Text(
                    "${chart.request.birthDate}  ${"%02d:%02d".format(chart.request.birthHour, chart.request.birthMinute)}  ${chart.request.gender.displayName}",
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                )
                Text(chart.lunarBirthText, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.66f))
            }
        }
    }
}

@Composable
private fun BaziChartTable(
    chart: BaziChart,
    onShenshaClick: (BaziShensha) -> Unit,
    onEntryClick: (EncyclopediaEntry) -> Unit = {},
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("四柱命盘", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("点击任意格查看详解", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, softWrap = false)
            }
            Column(Modifier.fillMaxWidth()) {
                ChartRow("四柱", chart.pillars, true, 42.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainPillarSlot(it.title)) }) {
                    Text(it.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                ChartRow("十神", chart.pillars, false, 42.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainTenGod(it.tenGod, it.title)) }) {
                    Text(it.tenGod, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                ChartRow("天干", chart.pillars, true, 54.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainStem(it.heavenlyStem)) }) {
                    BaziGlyphText(it.heavenlyStem, color = fiveElementColor(it.heavenlyStem), fontWeight = FontWeight.Bold, fontSize = 26.sp)
                }
                ChartRow("地支", chart.pillars, false, 54.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainBranch(it.earthlyBranch)) }) {
                    BaziGlyphText(it.earthlyBranch, color = fiveElementColor(it.earthlyBranch), fontWeight = FontWeight.Bold, fontSize = 26.sp)
                }
                ChartRow("藏干", chart.pillars, true, 84.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainHiddenStems(it)) }) { pillar ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        pillar.hiddenStems.forEach {
                            val isEnHs = LocalAppLanguage.current == ResolvedLanguage.EN
                            if (isEnHs) {
                                GanzhiText(
                                    text = "${it.stem} (${EnDomainDictionaries.TEN_GODS_SHORT[it.tenGod] ?: it.tenGod})",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    preserveGanzhiInEnglish = true,
                                )
                            } else {
                                GanzhiText("${it.stem}（${it.tenGod}）", fontSize = 10.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                ChartRow("纳音", chart.pillars, false, 46.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainNaYin(it.naYin)) }) {
                    Text(it.naYin, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
                ChartRow("空亡", chart.pillars, true, 42.dp, onPillarClick = { onEntryClick(BaziEncyclopedia.explainVoidBranches(it.voidBranches, it.title)) }) {
                    GanzhiText(it.voidBranches, fontSize = 10.sp, textAlign = TextAlign.Center, preserveGanzhiInEnglish = true)
                }
                PatternRow(chart, onClick = { onEntryClick(BaziEncyclopedia.explainPattern(chart.dayMasterProfile.pattern.name, chart.dayMasterProfile.pattern.basis)) })
                ChartRow("神煞", chart.pillars, false, 120.dp, alignTop = true) { pillar ->
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (pillar.shenSha.isEmpty()) {
                            Text("无命中", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                        }
                        pillar.shenSha.forEach { item ->
                            val isAfflicted = when (item.name) {
                                "禄神" -> chart.dayMasterProfile.luShen.isAfflicted
                                "天乙贵人" -> chart.dayMasterProfile.tianYi.isAfflicted
                                else -> false
                            }
                            ShenshaPill(item, isAfflicted = isAfflicted, onClick = { onShenshaClick(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternRow(chart: BaziChart, onClick: (() -> Unit)? = null) {
    val background = MaterialTheme.colorScheme.surface
    val border = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Row(
        modifier = if (onClick != null) Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable(onClick = onClick) else Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    ) {
        TableCell(
            modifier = Modifier.width(if (LocalAppLanguage.current == ResolvedLanguage.EN) 62.dp else 50.dp).fillMaxHeight().defaultMinSize(minHeight = 46.dp),
            background = background,
            border = border,
            alignTop = false,
        ) {
            Text("格局", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
        TableCell(
            modifier = Modifier.weight(1f).fillMaxHeight().defaultMinSize(minHeight = 46.dp),
            background = background,
            border = border,
            alignTop = false,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(chart.dayMasterProfile.pattern.name, fontWeight = FontWeight.Bold)
                Text(
                    chart.dayMasterProfile.pattern.basis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Composable
private fun ChartRow(
    label: String?,
    pillars: List<BaziPillar>,
    tinted: Boolean,
    minHeight: Dp,
    alignTop: Boolean = false,
    highlightCount: Int = 0,
    labelWidth: Dp = 50.dp,
    onPillarClick: ((BaziPillar) -> Unit)? = null,
    content: @Composable (BaziPillar) -> Unit,
) {
    val background = if (tinted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
    val border = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        if (label != null) {
            TableCell(Modifier.width(labelWidth).fillMaxHeight().defaultMinSize(minHeight = minHeight), background, border, alignTop) {
                Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
        }
        pillars.forEachIndexed { index, pillar ->
            val cellBackground = if (index < highlightCount) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (tinted) 0.72f else 0.48f)
            } else {
                background
            }
            val cellMod = Modifier.weight(1f).fillMaxHeight().defaultMinSize(minHeight = minHeight).let {
                if (onPillarClick != null) it.clickable { onPillarClick(pillar) } else it
            }
            TableCell(cellMod, cellBackground, border, alignTop) {
                content(pillar)
            }
        }
    }
}

@Composable
private fun TableCell(
    modifier: Modifier,
    background: Color,
    border: Color,
    alignTop: Boolean,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .background(background)
            .padding(0.5.dp)
            .background(border)
            .padding(0.5.dp)
            .background(background)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        contentAlignment = if (alignTop) Alignment.TopCenter else Alignment.Center,
    ) { content() }
}

@Composable
private fun ShenshaPill(item: BaziShensha, isAfflicted: Boolean = false, onClick: () -> Unit) {
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    val color = when {
        isAfflicted -> MaterialTheme.colorScheme.error
        item.nature == com.example.huangli.domain.model.ShenshaNature.AUSPICIOUS -> MaterialTheme.colorScheme.secondary
        item.nature == com.example.huangli.domain.model.ShenshaNature.INAUSPICIOUS -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(if (isEn) 8.dp else 50.dp),
        color = color.copy(alpha = 0.11f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.36f)),
    ) {
        Text(
            text = if (isEn) EnDomainDictionaries.shenshaCompactEn(item.name) else item.name,
            modifier = Modifier.padding(horizontal = if (isEn) 6.dp else 8.dp, vertical = 3.dp),
            color = color,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = if (isEn) 1 else 2,
            softWrap = !isEn,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun KeyInfoCard(
    chart: BaziChart,
    onViewFullGuidance: () -> Unit,
    onEntryClick: (EncyclopediaEntry) -> Unit = {},
) {
    val profile = chart.dayMasterProfile
    val explain: (String, String) -> Unit = { k, v -> onEntryClick(BaziEncyclopedia.explainKeyConcept(k, v)) }
    val useEl = profile.useGod.comprehensiveUseGod
    val joyEl = profile.useGod.comprehensiveJoyGod

    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 顶部标题栏
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "命盘信息",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "点击任意词条查看详解 · 学术派同源算法",
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onViewFullGuidance),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            "完整指导 ›",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. 核心三指标卡片（旺衰 / 喜用神 / 格局）
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // 日主旺衰
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { explain("日主旺衰", profile.strength.level.displayName) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("日主旺衰", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                profile.strength.level.displayName,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    "${profile.strength.supportPercent}分",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    // 喜用神
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onViewFullGuidance),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("喜用神", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = CircleShape, color = fiveElementColor(useEl)) {
                                    Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                                        Text(useEl, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(shape = CircleShape, color = fiveElementColor(joyEl).copy(alpha = 0.85f)) {
                                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                        Text(joyEl, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                "用$useEl · 喜$joyEl",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }

                    // 格局
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEntryClick(BaziEncyclopedia.explainPattern(profile.pattern.name, profile.pattern.basis)) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.38f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("命局格局", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                profile.pattern.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.tertiary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "看释义 ›",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // 格局依据条
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onEntryClick(BaziEncyclopedia.explainPattern(profile.pattern.name, profile.pattern.basis)) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                ) {
                    Text(
                        "格局依据：${profile.pattern.basis}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp,
                    )
                }

                // 传统特别提示（如有）
                chart.traditionalNotices.forEach { notice ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(notice.title, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${notice.message}（依据：${notice.evidence}）", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }

                // 2. 胎元 · 命宫 · 身宫 三宫并排
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "胎元" to chart.fetalOrigin,
                        "命宫" to chart.ownSign,
                        "身宫" to chart.bodySign,
                    ).forEach { (label, value) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { explain(label, value) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                GanzhiText(value, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // 3. 常用神煞：禄神 / 文昌 / 五鬼 三列并排 + 天乙贵人独立全宽卡（避免长文折行拉出空白）
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpiritMiniCard(
                            label = "禄神",
                            text = profile.luShen.displayText,
                            isAfflicted = profile.luShen.isAfflicted,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { explain("禄神", profile.luShen.displayText) },
                        )
                        SpiritMiniCard(
                            label = "文昌",
                            text = profile.wenChang.displayText,
                            isAfflicted = false,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { explain("文昌", profile.wenChang.displayText) },
                        )
                        SpiritMiniCard(
                            label = "五鬼",
                            text = profile.wuGui.displayText,
                            isAfflicted = false,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { explain("五鬼", profile.wuGui.displayText) },
                        )
                    }
                    SpiritMiniCard(
                        label = "天乙贵人",
                        text = profile.tianYi.displayText,
                        isAfflicted = profile.tianYi.isAfflicted,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { explain("天乙贵人", profile.tianYi.displayText) },
                    )
                }

                // 4. 天干 / 地支合冲刑害
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                Text("天干", modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(chart.heavenlyStemNote, modifier = Modifier.weight(1f), fontSize = 12.5.sp, lineHeight = 18.sp)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)) {
                                Text("地支", modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(chart.earthlyBranchNote, modifier = Modifier.weight(1f), fontSize = 12.5.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpiritMiniCard(
    label: String,
    text: String,
    isAfflicted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (isAfflicted) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
        },
        border = BorderStroke(
            0.6.dp,
            if (isAfflicted) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAfflicted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Text("›", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = text,
                color = if (isAfflicted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullGuidanceSheet(chart: BaziChart, onDismiss: () -> Unit, onOpenLife: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("完整指导", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("关闭") }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 24.dp),
            ) {
                item { Button(onOpenLife, Modifier.fillMaxWidth().padding(bottom = 12.dp)) { Text("人生分析 · 财运 / 官运 / 婚姻 / 桃花") } }
                item { PaipanWebPromoCard(compact = true, modifier = Modifier.padding(bottom = 12.dp)) }
                item { UseGodAnalysisCard(chart) }
            }
        }
    }
}

private const val PAIPAN_PROMO_URL = "https://paipan.srzxkj.com/?from=huangli_app"

@Composable
private fun PaipanWebPromoCard(compact: Boolean = false, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val openPaipanWeb = {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PAIPAN_PROMO_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
        Unit
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "专业八字排盘 · 官网深度版",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        "专业版",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(
                "本页为简洁排盘（已与专业排盘采用同一套学术派旺衰与喜用算法）。如需查看真太阳时校正、全盘铁口直断、十年大运财运/婚姻走势、神煞格局详解及 AI 大师问答，请前往专业排盘官网：",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Button(
                onClick = openPaipanWeb,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("前往完整排盘官网（paipan.srzxkj.com）↗", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun UseGodAnalysisCard(chart: BaziChart) {
    val strength = chart.dayMasterProfile.strength
    val analysis = chart.dayMasterProfile.useGod
    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("旺衰与喜用神", style = MaterialTheme.typography.titleLarge)
                Text(
                    "按月令、根气、透干、生扶克泄耗、合冲刑害逐层推导",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StrengthFlag("得令", strength.deLing, Modifier.weight(1f))
                StrengthFlag("得地", strength.deDi, Modifier.weight(1f))
                StrengthFlag("得助", strength.deZhu, Modifier.weight(1f))
                StrengthFlag("有根", strength.hasRoot, Modifier.weight(1f))
            }
            AnalysisSection("旺衰依据") {
                InfoLine("旺衰", strength.summary)
                InfoLine("月令", strength.monthCommandText)
                InfoLine("根气", strength.rootText)
                InfoLine("根数", "强根 ${strength.strongRootCount} · 弱根 ${strength.weakRootCount}")
                InfoLine("结论", "${strength.level.displayName} · 当前 ${strength.supportPercent}分")
            }
            AnalysisSection("距离均衡") {
                val target = BaziBalanceCalculator.toFifty(chart.dayMaster, analysis.comprehensiveUseGod, strength)
                val score = BaziBalanceCalculator.attributeScore(target)
                InfoLine("当前旺衰分", "${score.baseScore}分 / 100 · ${strength.level.displayName}")
                InfoLine("均衡线", "50分")
                InfoLine("能量牌建议", automaticCardAdvice(score, target.element))
                EvidenceText("页面只显示当前命盘得分；能量牌用量由系统根据与均衡线的距离自动建议。")
            }
            AnalysisSection("从格复核") {
                InfoLine("判定", analysis.followPattern)
                analysis.followEvidence.forEach { EvidenceText(it) }
            }
            AnalysisSection("四层取用") {
                InfoLine("扶抑", "用${analysis.fuyiUseGod} · 喜${analysis.fuyiJoyGod}")
                EvidenceText(analysis.fuyiReason)
                InfoLine(
                    "调候",
                    "首取${analysis.tiaohouPrimary} · 次取${analysis.tiaohouSecondary} · 再取${analysis.tiaohouThird}",
                )
                EvidenceText("${analysis.tiaohouStatus}。${analysis.tiaohouReason}")
                InfoLine("通关", "${analysis.tongguanUseGod} · ${analysis.tongguanReason}")
                InfoLine("综合", "用${analysis.comprehensiveUseGod} · 喜${analysis.comprehensiveJoyGod}")
            }
            AnalysisSection("五行模拟排序") {
                analysis.ranking.forEach { score -> UseScoreItem(score) }
            }
            AnalysisSection("合冲刑害") {
                analysis.interactionEvidence.forEach { EvidenceText(it) }
                analysis.transformationEvidence.forEach { EvidenceText(it) }
            }
            AnalysisSection("逐项权重") {
                strength.evidence.forEach { EvidenceText(it) }
            }
        }
    }
}

@Composable
private fun StrengthFlag(label: String, active: Boolean, modifier: Modifier = Modifier) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = if (active) 0.14f else 0.07f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.32f)),
    ) {
        Column(Modifier.padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold, color = color, fontSize = 12.sp)
            Text(if (active) "是" else "否", color = color, fontSize = 10.sp)
        }
    }
}

@Composable
private fun AnalysisSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.46f), RoundedCornerShape(15.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun EvidenceText(text: String) {
    Text("• $text", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 18.sp)
}

private fun automaticCardAdvice(
    score: com.example.huangli.data.real.BaziAttributeScore,
    element: String,
): String {
    if (score.recommendedCardCount == 0) return "当前不建议为了凑分继续增加${element}属性"
    return "优先${element}属性，系统建议 ${score.recommendedCardCount} 件"
}

@Composable
private fun UseScoreItem(score: com.example.huangli.domain.model.ElementUseScore) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Row(
            Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(shape = CircleShape, color = fiveElementColor(score.element)) {
                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    Text(score.element, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(score.role, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${score.score.toInt()} 分", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Text(score.explanation, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                score.penalties.forEach {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: String,
    valueColor: Color? = null,
    colorGanzhi: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = if (onClick != null) Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 2.dp) else Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.width(if (LocalAppLanguage.current == ResolvedLanguage.EN) 108.dp else 64.dp))
        if (colorGanzhi) {
            GanzhiText(value, modifier = Modifier.weight(1f), color = valueColor ?: MaterialTheme.colorScheme.onSurface)
        } else {
            Text(value, modifier = Modifier.weight(1f), color = valueColor ?: MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun BoneWeightCard(chart: BaziChart, onEntryClick: ((EncyclopediaEntry) -> Unit)? = null) {
    val result = chart.boneWeight
    ElevatedCard(
        modifier = if (onEntryClick != null) {
            Modifier.fillMaxWidth().clickable {
                onEntryClick(BaziEncyclopedia.explainKeyConcept("称骨", "${result.displayWeight}\n${result.poem}"))
            }
        } else {
            Modifier.fillMaxWidth()
        },
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("称骨", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)) {
                    Text(
                        result.displayWeight,
                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                result.parts.forEach { part ->
                    Surface(Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(part.label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${part.qian}钱", fontWeight = FontWeight.Bold)
                            Text(part.source, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            Text(result.poem, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 23.sp)
        }
    }
}

@Composable
private fun LuckCycleCard(chart: BaziChart, calculator: BaziCalculator, locateCurrentToken: Int) {
    val today = remember(chart.request, locateCurrentToken) { LocalDate.now(chart.request.zoneId) }
    val initial = remember(chart, calculator, locateCurrentToken) { FortuneSelectionLocator.locate(chart, calculator, today) }
    var selectedDecadeIndex by rememberSaveable(chart.request, locateCurrentToken) { mutableIntStateOf(initial.decadeIndex) }
    var selectedAnnualIndex by rememberSaveable(chart.request, locateCurrentToken) { mutableIntStateOf(initial.annualIndex) }
    var selectedMonthIndex by rememberSaveable(chart.request, locateCurrentToken) { mutableIntStateOf(initial.monthIndex) }
    var selectedDayIndex by rememberSaveable(chart.request, locateCurrentToken) { mutableIntStateOf(initial.dayIndex) }
    var autoLocated by rememberSaveable(chart.request, locateCurrentToken) { mutableStateOf(initial.exactDate) }
    var selectedShensha by remember { mutableStateOf<BaziShensha?>(null) }
    val luck = chart.luckCycle
    val selectedDecade = luck.decades[selectedDecadeIndex]
    val selectedAnnual = selectedDecade.annualFortunes[selectedAnnualIndex]
    val selection = remember(
        chart,
        selectedDecadeIndex,
        selectedAnnualIndex,
        selectedMonthIndex,
        selectedDayIndex,
        calculator,
    ) {
        calculator.calculateFortuneSelection(
            chart = chart,
            decade = selectedDecade,
            annual = selectedAnnual,
            monthIndex = selectedMonthIndex,
            dayIndex = selectedDayIndex,
        )
    }
    val natalBranches = remember(chart) { chart.pillars.map { it.earthlyBranch } }
    val annualPsychology = remember(chart, selectedAnnual) {
        TraditionalPersonalRuleEngine.annualPsychology(natalBranches, selectedAnnual.pillar.takeLast(1))
    }
    val fourStrike = remember(chart, selectedAnnual, selection.selectedDay) {
        TraditionalPersonalRuleEngine.fourStrike(
            natalYearBranch = chart.pillars.first().earthlyBranch,
            currentYearBranch = selectedAnnual.pillar.takeLast(1),
            currentDayBranch = selection.selectedDay.pillar.takeLast(1),
        )
    }
    val decadeListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedDecadeIndex)
    val annualListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedAnnualIndex)
    val monthListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedMonthIndex)
    val dayListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedDayIndex)
    LaunchedEffect(chart.request, locateCurrentToken) {
        decadeListState.scrollToItem(selectedDecadeIndex)
        annualListState.scrollToItem(selectedAnnualIndex)
        monthListState.scrollToItem(selectedMonthIndex)
        dayListState.scrollToItem(selectedDayIndex)
    }
    LaunchedEffect(selectedDecadeIndex, selectedAnnualIndex) {
        annualListState.scrollToItem(selectedAnnualIndex)
    }
    LaunchedEffect(selectedAnnualIndex, selectedMonthIndex) {
        monthListState.scrollToItem(selectedMonthIndex)
    }
    LaunchedEffect(selectedMonthIndex, selectedDayIndex) {
        dayListState.scrollToItem(selectedDayIndex)
    }

    selectedShensha?.let { shensha ->
        ShenshaDialog(shensha = shensha, onDismiss = { selectedShensha = null })
    }

    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("大运与流年排盘", style = MaterialTheme.typography.titleLarge)
                    Text("${luck.direction} · ${luck.childLimitText}起运", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(luck.startTimeText, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            }
            if (autoLocated) {
                Text(
                    "已自动定位到今天 ${today.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))}",
                    Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                )
            }

            FortuneCombinedTable(chart, selectedDecade, selectedAnnual, selection)

            Text("选择大运", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
            LazyRow(
                state = decadeListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(luck.decades) { index, decade ->
                    DecadeCard(
                        decade,
                        selected = index == selectedDecadeIndex,
                        onClick = {
                            selectedDecadeIndex = index
                            selectedAnnualIndex = 0
                            selectedMonthIndex = 0
                            selectedDayIndex = 0
                            autoLocated = false
                        },
                    )
                }
            }
            GanzhiText(
                "选择流年 · ${selectedDecade.pillar}大运 ${selectedDecade.startAge}—${selectedDecade.endAge}岁",
                Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            LazyRow(
                state = annualListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                itemsIndexed(selectedDecade.annualFortunes) { index, year ->
                    AnnualFortuneCard(
                        annual = year,
                        selected = index == selectedAnnualIndex,
                        onClick = {
                            selectedAnnualIndex = index
                            selectedMonthIndex = 0
                            selectedDayIndex = 0
                            autoLocated = false
                        },
                    )
                }
            }

            Text(
                "选择流月 · ${selectedAnnual.year}年",
                Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            LazyRow(
                state = monthListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                itemsIndexed(selection.months) { index, month ->
                    MonthlyFortuneCard(
                        month = month,
                        selected = index == selectedMonthIndex,
                        onClick = {
                            selectedMonthIndex = index
                            selectedDayIndex = 0
                            autoLocated = false
                        },
                    )
                }
            }

            Text(
                "选择流日 · ${selection.selectedMonth.startDate.monthValue}月${selection.selectedMonth.startDate.dayOfMonth}日—" +
                    "${selection.selectedMonth.endDate.monthValue}月${selection.selectedMonth.endDate.dayOfMonth}日",
                Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            LazyRow(
                state = dayListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                itemsIndexed(selection.days) { index, day ->
                    DailyFortuneCard(
                        day = day,
                        selected = index == selectedDayIndex,
                        onClick = { selectedDayIndex = index; autoLocated = false },
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
            FortuneRelation("天干作用", selection.heavenlyStemNote)
            FortuneRelation("地支作用", selection.earthlyBranchNote)
            if (annualPsychology.isNotEmpty() || fourStrike != null) {
                TraditionalFortuneNoticeCard(annualPsychology, fourStrike)
            }
            AnnualStrengthCard(
                decade = selectedDecade,
                annual = selectedAnnual,
                natalStrength = chart.dayMasterProfile.strength,
                strength = selection.annualStrength,
                dayMaster = chart.dayMaster,
                preferredElement = chart.dayMasterProfile.useGod.comprehensiveUseGod,
            )
            FortuneShenshaStrip(
                label = "大运神煞",
                items = selectedDecade.chartPillar.shenSha,
                onClick = { selectedShensha = it },
            )
            FortuneShenshaStrip(
                label = "流年神煞",
                items = selectedAnnual.chartPillar.shenSha,
                onClick = { selectedShensha = it },
            )
            FortuneShenshaStrip(
                label = "流月神煞",
                items = selection.monthChartPillar.shenSha,
                onClick = { selectedShensha = it },
            )
            FortuneShenshaStrip(
                label = "流日神煞",
                items = selection.dayChartPillar.shenSha,
                onClick = { selectedShensha = it },
            )
        }
    }
}

@Composable
private fun TraditionalFortuneNoticeCard(
    psychology: List<com.example.huangli.domain.model.TraditionalRuleNotice>,
    fourStrike: com.example.huangli.data.real.FourStrikeMatch?,
) {
    Surface(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            psychology.forEach { notice ->
                Text(notice.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(notice.message, color = MaterialTheme.colorScheme.onErrorContainer)
                Text("依据：${notice.evidence}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
            }
            fourStrike?.let { match ->
                if (psychology.isNotEmpty()) HorizontalDivider(color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.22f))
                Text(match.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(match.message, color = MaterialTheme.colorScheme.onErrorContainer)
                Text("依据：${match.evidence}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
                Text("传统神煞提示不等于现实中必然发生灾祸。", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
            }
        }
    }
}

@Composable
private fun FortuneCombinedTable(
    chart: BaziChart,
    decade: DecadeFortunePeriod,
    annual: AnnualFortune,
    selection: FortuneSelectionChart,
) {
    val pillars = listOf(
        selection.dayChartPillar,
        selection.monthChartPillar,
        annual.chartPillar,
        decade.chartPillar,
    ) + chart.pillars
    val density = LocalDensity.current
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    val tenGodColWidth = with(density) { FortuneTenGodFontSize.toDp() } * (if (isEn) 2.25f else 1f) + 2.dp
    // 为干支、十神和间隔预留各自宽度，同时适配系统与 App 大字设置。
    val minPillarWidth = with(density) {
        FortunePillarFontSize.toDp()
    } + tenGodColWidth + 14.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val tableWidth = maxOf(maxWidth, minPillarWidth * pillars.size)
        Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            Column(Modifier.width(tableWidth)) {
                TextChartRow(pillars.map(BaziPillar::title), tinted = true, minHeight = 39.dp, highlightCount = 4)
                TextChartRow(
                    values = listOf(
                        "${selection.selectedDay.date.monthValue}月\n${selection.selectedDay.date.dayOfMonth}日",
                        "${selection.selectedMonth.startDate.monthValue}月\n${selection.selectedMonth.startDate.dayOfMonth}日",
                        "${annual.age}岁\n${annual.year}",
                        "${decade.startAge}岁\n${decade.startYear}",
                    ) + List(4) { "·" },
                    tinted = false,
                    minHeight = 52.dp,
                    highlightCount = 4,
                )
                ChartRow(null, pillars, tinted = true, minHeight = 58.dp, highlightCount = 4) {
                    CompactStemCell(it)
                }
                ChartRow(null, pillars, tinted = false, minHeight = 62.dp, highlightCount = 4) {
                    CompactBranchCell(it)
                }
            }
        }
    }
}

@Composable
private fun CompactStemCell(pillar: BaziPillar) {
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    val isDayMaster = pillar.tenGod == "元男" || pillar.tenGod == "元女"
    val tenGodLabel = when {
        isEn && isDayMaster -> "Self"
        isDayMaster -> pillar.tenGod.toCharArray().joinToString("\n")
        else -> tenGodShortName(pillar.tenGod)
    }
    val columnWidth = with(LocalDensity.current) { FortuneTenGodFontSize.toDp() } * (if (isEn) 2.25f else 1f) + 2.dp
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).defaultMinSize(minHeight = 42.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            BaziGlyphText(
                pillar.heavenlyStem,
                color = fiveElementColor(pillar.heavenlyStem),
                fontWeight = FontWeight.Bold,
                fontSize = FortunePillarFontSize,
            )
        }
        Text(
            tenGodLabel,
            modifier = Modifier
                .align(Alignment.Top)
                .width(columnWidth)
                .offset(x = FortuneTenGodOffsetX, y = (-4).dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = FortuneTenGodFontSize,
            lineHeight = FortuneTenGodLineHeight,
            textAlign = TextAlign.Center,
            softWrap = false,
        )
    }
}

@Composable
private fun CompactBranchCell(pillar: BaziPillar) {
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    val columnWidth = with(LocalDensity.current) { FortuneTenGodFontSize.toDp() } * (if (isEn) 2.25f else 1f) + 2.dp
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).defaultMinSize(minHeight = 46.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            BaziGlyphText(
                pillar.earthlyBranch,
                color = fiveElementColor(pillar.earthlyBranch),
                fontWeight = FontWeight.Bold,
                fontSize = FortunePillarFontSize,
            )
        }
        Column(
            modifier = Modifier.width(columnWidth).offset(x = FortuneTenGodOffsetX),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            pillar.hiddenStems.forEach { hidden ->
                Text(
                    tenGodShortName(hidden.tenGod),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = FortuneTenGodFontSize,
                    lineHeight = FortuneTenGodLineHeight,
                    softWrap = false,
                    maxLines = 1,
                )
            }
        }
    }
}

private val FortunePillarFontSize = 20.sp
private val FortuneTenGodFontSize = 11.sp
private val FortuneTenGodLineHeight = 14.sp
private val FortuneTenGodOffsetX = 3.dp

@Composable
private fun TextChartRow(
    values: List<String>,
    tinted: Boolean,
    minHeight: Dp,
    highlightCount: Int,
) {
    val background = if (tinted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
    val border = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        values.forEachIndexed { index, value ->
            val cellBackground = if (index < highlightCount) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (tinted) 0.72f else 0.48f)
            } else {
                background
            }
            TableCell(Modifier.weight(1f).fillMaxHeight().defaultMinSize(minHeight = minHeight), cellBackground, border, false) {
                Text(value, fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MonthlyFortuneCard(month: MonthlyFortune, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${month.startDate.monthValue}/${month.startDate.dayOfMonth}—${month.endDate.monthValue}/${month.endDate.dayOfMonth}",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            GanzhiText(
                month.pillar,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                preserveGanzhiInEnglish = true,
            )
        }
    }
}

@Composable
private fun DailyFortuneCard(day: DailyFortune, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${day.date.monthValue}/${day.date.dayOfMonth}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            GanzhiText(
                day.pillar,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                preserveGanzhiInEnglish = true,
            )
        }
    }
}

@Composable
private fun AnnualFortuneCard(annual: AnnualFortune, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(annual.year.toString(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GanzhiText(
                annual.pillar,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                preserveGanzhiInEnglish = true,
            )
            Text("${annual.age}岁", fontSize = 10.sp)
        }
    }
}

@Composable
private fun FortuneRelation(label: String, value: String) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

@Composable
private fun AnnualStrengthCard(
    decade: DecadeFortunePeriod,
    annual: AnnualFortune,
    natalStrength: DayMasterStrengthResult,
    strength: DayMasterStrengthResult,
    dayMaster: String,
    preferredElement: String,
) {
    val target = BaziBalanceCalculator.toFifty(dayMaster, preferredElement, strength)
    val score = BaziBalanceCalculator.attributeScore(target)
    val change = strength.supportPercent - natalStrength.supportPercent
    val changeText = when {
        change > 0 -> "上升 $change 分"
        change < 0 -> "下降 ${-change} 分"
        else -> "分数未变"
    }
    val decadeText = fortunePillarEffect(decade.chartPillar)
    val annualText = fortunePillarEffect(annual.chartPillar)
    val dynamicRelations = strength.evidence.filter {
        (it.contains("大运支") || it.contains("流年支")) &&
            it.contains(Regex("冲|刑|害|破"))
    }.distinct().take(3)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("流年身强身弱", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            GanzhiText("${annual.year}年 ${annual.pillar}：${strength.level.displayName} · ${score.baseScore}分", fontWeight = FontWeight.Bold)
            Text(
                "已重算：原局 ${natalStrength.supportPercent}分 → 当前 ${score.baseScore}分，$changeText。",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
            GanzhiText(
                "$decadeText；$annualText。",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
            dynamicRelations.forEach { relation -> GanzhiText(relation, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            Text(automaticCardAdvice(score, target.element), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun fortunePillarEffect(pillar: BaziPillar): String {
    val stemEffect = tenGodEffect(pillar.tenGod)
    val hidden = pillar.hiddenStems.joinToString("、") { "${it.stem}${tenGodShortName(it.tenGod)}${tenGodEffect(it.tenGod)}" }
    return "${pillar.title}${pillar.heavenlyStem}${pillar.earthlyBranch}：干${pillar.heavenlyStem}${tenGodShortName(pillar.tenGod)}$stemEffect，支藏$hidden"
}

private fun tenGodEffect(tenGod: String): String = when (tenGod) {
    "比肩", "劫财" -> "帮身"
    "正印", "偏印", "枭神" -> "生身"
    "食神", "伤官" -> "泄身"
    "正财", "偏财" -> "耗身"
    "正官", "七杀", "偏官" -> "克身"
    else -> ""
}

@Composable
private fun FortuneShenshaStrip(label: String, items: List<BaziShensha>, onClick: (BaziShensha) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        if (items.isEmpty()) {
            Text("未见常用神煞", Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        } else {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items.forEach { item -> ShenshaPill(item, onClick = { onClick(item) }) }
            }
        }
    }
}

@Composable
private fun DecadeCard(decade: DecadeFortunePeriod, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            GanzhiText(
                decade.pillar,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                preserveGanzhiInEnglish = true,
            )
            Text("${decade.startAge}岁", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${decade.startYear}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ShenshaDialog(shensha: BaziShensha, onDismiss: () -> Unit) {
    val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
    val enName = EnDomainDictionaries.shenshaEn(shensha.name)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEn) "$enName · ${shensha.nature.displayName}" else "${shensha.name} · ${shensha.nature.displayName}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (isEn) "$enName is a traditional symbolic star (${AppLocalization.localize(shensha.nature.displayName, ResolvedLanguage.EN)}) in classical Four Pillars Bazi, used for personality, interpersonal, and timing nuance." else BaziEncyclopedia.enrichShenshaMeaning(shensha.name, shensha.meaning),
                    style = MaterialTheme.typography.bodyMedium,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                Text("命中依据", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = if (isEn) AppLocalization.localize(shensha.evidence, ResolvedLanguage.EN) else shensha.evidence,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text("传统神煞提示不等于现实中必然发生灾祸。", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@Composable
private fun BaziEncyclopediaDialog(rawEntry: EncyclopediaEntry, onDismiss: () -> Unit) {
    val entry = AppLocalization.localizeEncyclopedia(rawEntry, LocalAppLanguage.current)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        entry.badge,
                        Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(entry.title, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(entry.summary, style = MaterialTheme.typography.bodyLarge)
                if (entry.currentDetail.isNotBlank()) {
                    HorizontalDivider()
                    Text("本盘解读", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(entry.currentDetail)
                }
                if (entry.referenceNote.isNotBlank()) {
                    HorizontalDivider()
                    Text("参考说明", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text(entry.referenceNote, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePicker(initialDate: LocalDate, onDismiss: () -> Unit, onConfirm: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDate.toEpochDay() * MILLIS_PER_DAY)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onConfirm(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
            }) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthTimePicker(initialHour: Int, initialMinute: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = true)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("选择出生时刻", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                TimePicker(state = state)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(onClick = { onConfirm(state.hour, state.minute) }) { Text("确定") }
                }
            }
        }
    }
}

@Composable
private fun natureColor(nature: ShenshaNature): Color = when (nature) {
    ShenshaNature.AUSPICIOUS -> MaterialTheme.colorScheme.secondary
    ShenshaNature.NEUTRAL -> MaterialTheme.colorScheme.tertiary
    ShenshaNature.INAUSPICIOUS -> MaterialTheme.colorScheme.primary
}

private fun tenGodShortName(name: String): String = when (name) {
    "正财" -> "财"
    "偏财" -> "才"
    "正官" -> "官"
    "七杀", "偏官" -> "杀"
    "食神" -> "食"
    "伤官" -> "伤"
    "正印" -> "印"
    "偏印" -> "枭"
    "劫财" -> "劫"
    "比肩" -> "比"
    "元男", "元女" -> "元"
    else -> name.take(1)
}

private const val MILLIS_PER_DAY = 86_400_000L

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun BaziScreenPreview() {
    HuangliTheme {
        BaziScreen(
            initialDate = LocalDate.of(1990, 6, 15),
            initialHour = 14,
            initialMinute = 28,
            initialGender = BaziGender.MALE,
            calculator = TymeBaziCalculator(),
            contentPadding = PaddingValues(),
            isFavorite = { false },
            onToggleFavorite = {},
            onChartUsed = {},
            onBack = {},
        )
    }
}
