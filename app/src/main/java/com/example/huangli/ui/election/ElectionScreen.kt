package com.example.huangli.ui.election

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.*
import com.example.huangli.data.AppContainer
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.ui.i18n.resolveAuto
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.huangli.data.local.ElectionFavoritesRepository
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.calculator.ElectionCalculator
import com.example.huangli.domain.model.*
import com.example.huangli.ui.common.BaziGlyphText
import com.example.huangli.ui.common.GanzhiText
import com.example.huangli.ui.common.fiveElementColor
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun ElectionScreen(
    initialDate: LocalDate,
    calculator: ElectionCalculator,
    savedBazi: List<SavedBazi>,
    personalBazi: SavedBazi? = null,
    initialSavedId: String? = null,
    contentPadding: PaddingValues,
    onOpenDay: (LocalDate) -> Unit,
    onBack: () -> Unit,
) {
    val vm: ElectionViewModel = viewModel(factory = remember(calculator) { viewModelFactory { initializer { ElectionViewModel(calculator) } } })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val favoritesRepository = remember { AppContainer.electionFavoritesRepository(context.applicationContext) }
    val favorites by favoritesRepository.state.collectAsStateWithLifecycle()
    var activityName by rememberSaveable { mutableStateOf(ElectionActivity.ENTER_HOME.name) }
    var selectedCategoryIdx by rememberSaveable { mutableIntStateOf(0) }
    var selectedCatalogTerm by rememberSaveable { mutableStateOf("入宅") }
    var customActivityInput by rememberSaveable { mutableStateOf("") }
    var customFallbackTerm by rememberSaveable { mutableStateOf("祈福") }
    val boundedInitialDate = initialDate.coerceIn(ElectionMinDate, ElectionMaxDate)
    var startDay by rememberSaveable { mutableLongStateOf(boundedInitialDate.toEpochDay()) }
    var endDay by rememberSaveable { mutableLongStateOf(boundedInitialDate.plusDays(29).coerceAtMost(ElectionMaxDate).toEpochDay()) }
    var timeMode by rememberSaveable { mutableIntStateOf(1) }
    var weekends by rememberSaveable { mutableStateOf(false) }
    val availableBazi = listOfNotNull(personalBazi) + savedBazi
    var participantIds by rememberSaveable { mutableStateOf(listOfNotNull(personalBazi?.id)) }
    var previousPersonalId by rememberSaveable { mutableStateOf(personalBazi?.id) }
    var excludeClashes by rememberSaveable { mutableStateOf(false) }
    var showExcluded by rememberSaveable { mutableStateOf(false) }
    var favoritesTab by rememberSaveable { mutableStateOf(!initialSavedId.isNullOrBlank()) }
    var consumedInitialSavedId by rememberSaveable { mutableStateOf(false) }
    var datePicker by rememberSaveable { mutableStateOf<String?>(null) }
    var useLunarRangePicker by rememberSaveable { mutableStateOf(false) }
    var inputError by rememberSaveable { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<SavedElection?>(null) }

    LaunchedEffect(initialSavedId, favorites) {
        if (!consumedInitialSavedId && !initialSavedId.isNullOrBlank()) {
            favoritesTab = true
            val decoded = runCatching { Uri.decode(initialSavedId) }.getOrDefault(initialSavedId)
            val match = favorites.firstOrNull { it.id == initialSavedId || it.id == decoded }
            if (match != null) {
                selected = match
                consumedInitialSavedId = true
            }
        }
    }
    val activity = ElectionActivity.valueOf(activityName)
    val startDate = LocalDate.ofEpochDay(startDay)
    val endDate = LocalDate.ofEpochDay(endDay)
    val participants = availableBazi.filter { it.id in participantIds }
    var previousParticipants by remember { mutableStateOf(participants) }
    LaunchedEffect(availableBazi) {
        val selectedPersonal = previousPersonalId != null && previousPersonalId in participantIds
        val validIds = availableBazi.map { it.id }.toSet()
        val updatedIds = participantIds.filter { it in validIds }.toMutableList()
        if (selectedPersonal && personalBazi != null && personalBazi.id !in updatedIds) updatedIds.add(0, personalBazi.id)
        if (updatedIds != participantIds) { vm.clear(); participantIds = updatedIds.take(2) }
        previousPersonalId = personalBazi?.id
    }
    LaunchedEffect(participants) {
        if (participants != previousParticipants) { vm.clear(); previousParticipants = participants }
    }
    fun change(block: () -> Unit) { vm.clear(); inputError = null; block() }

    datePicker?.let { target ->
        ElectionDatePicker(
            initial = if (target == "start") startDate else endDate,
            initialLunarMode = useLunarRangePicker,
            onDismiss = { datePicker = null },
        ) { date, pickedLunar ->
            useLunarRangePicker = pickedLunar
            change {
                if (target == "start") {
                    startDay = date.toEpochDay()
                    if (endDay < startDay) endDay = (startDay + 29).coerceAtMost(ElectionMaxDate.toEpochDay())
                } else endDay = date.toEpochDay()
            }
            datePicker = null
        }
    }

    selected?.let { item ->
        ElectionDetailSheet(
            saved = item,
            isFavorite = favorites.any { it.id == item.id },
            onToggleFavorite = { favoritesRepository.toggle(item) },
            onOpenDay = { selected = null; onOpenDay(item.slot.start.toLocalDate()) },
            onSaveToNotes = {
                val slot = item.slot
                val solarDate = slot.start.toLocalDate()
                val lunarFull = slot.lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(solarDate) }
                val note = CalendarNote(
                    id = java.util.UUID.randomUUID().toString(),
                    date = solarDate,
                    title = "${item.effectiveTitle} · 择吉日",
                    content = "阳历：$solarDate ${timeRange(slot)}\n农历：$lunarFull\n评级：${slot.grade.displayName} · 四柱：${slot.pillars.joinToString(" ")}",
                    tag = "择吉",
                    repeatRuleLabel = NoteBatchGenerator.formatLunarShort(solarDate),
                )
                AppContainer.dailyRecordsRepository(context).upsertNote(note)
                Toast.makeText(context, "已保存到记事（含阳历 + 农历日期）", Toast.LENGTH_SHORT).show()
            },
            onCalendar = {
                val slot = item.slot
                val solarDate = slot.start.toLocalDate()
                val lunarFull = slot.lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(solarDate) }
                val intent = Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, "${item.effectiveTitle}（$lunarFull）· 黄历择日")
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, slot.start.atZone(ChinaZone).toInstant().toEpochMilli())
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, slot.endExclusive.atZone(ChinaZone).toInstant().toEpochMilli())
                    .putExtra(CalendarContract.Events.EVENT_TIMEZONE, ChinaZone.id)
                    .putExtra(CalendarContract.Events.DESCRIPTION, "阳历：$solarDate ${timeRange(slot)}\n农历：$lunarFull\n${slot.grade.displayName}；四柱 ${slot.pillars.joinToString(" ")}。请在日历中设置提醒并确认保存。")
                try { context.startActivity(intent) } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, AppLocalization.localize("未找到可添加日程的日历应用，可以先收藏此时段", AppContainer.personalizationRepository(context).state.value.language.resolveAuto()), Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { selected = null },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("election_screen"),
        contentPadding = PaddingValues(16.dp, contentPadding.calculateTopPadding() + 10.dp, 16.dp, contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "返回日历") }
                Column(Modifier.weight(1f)) {
                    Text("择吉日", style = MaterialTheme.typography.headlineMedium)
                    Text("按事项选日 · 按日选时", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!favoritesTab, { favoritesTab = false }, label = { Text("筛选日期") })
                FilterChip(favoritesTab, { favoritesTab = true }, label = { Text("我的择日收藏 · ${favorites.size}") })
            }
        }
        if (favoritesTab) {
            if (favorites.isEmpty()) item { ElectionMessage("还没有择日收藏", "筛选后点击时段，在详情中收藏。") }
            items(favorites, key = { "saved:${it.id}" }) { item ->
                OutlinedCard(onClick = { selected = item }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.effectiveTitle, fontWeight = FontWeight.Bold)
                        Text("阳历 ${item.slot.start.toLocalDate()}  ${timeRange(item.slot)}")
                        Text(
                            text = "农历 ${item.slot.lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(item.slot.start.toLocalDate()) }}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                        GanzhiText("${item.slot.grade.displayName} · ${item.slot.pillars.joinToString(" ")}", color = gradeColor(item.slot.grade))
                        Text(item.participants.joinToString("、").ifBlank { "通用黄历" }, fontSize = 12.sp)
                        Text("已保存的筛选结果，点击查看依据或添加日程", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            item {
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val isCustomTab = selectedCategoryIdx == ElectionCustomTermResolver.CATEGORY_CATALOG.size
                        val currentDisplayTitle = if (activity == ElectionActivity.CUSTOM) {
                            customActivityInput.trim().ifBlank { selectedCatalogTerm.ifBlank { "自定义事项" } }
                        } else {
                            activity.displayName
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("要办什么事", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "已选：$currentDisplayTitle",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                        // 5 大分类 + 自定义标签栏
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ElectionCustomTermResolver.CATEGORY_CATALOG.forEachIndexed { idx, (catName, _) ->
                                val active = selectedCategoryIdx == idx
                                FilterChip(
                                    selected = active,
                                    onClick = { selectedCategoryIdx = idx },
                                    label = { Text(catName, fontSize = 12.sp) },
                                )
                            }
                            FilterChip(
                                selected = isCustomTab,
                                onClick = {
                                    selectedCategoryIdx = ElectionCustomTermResolver.CATEGORY_CATALOG.size
                                    change { activityName = ElectionActivity.CUSTOM.name }
                                },
                                label = { Text("自定义", fontSize = 12.sp) },
                            )
                        }
                        if (!isCustomTab) {
                            val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
                            val cols = if (isEn) 2 else 4
                            val currentTerms = ElectionCustomTermResolver.CATEGORY_CATALOG[selectedCategoryIdx].second
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                currentTerms.chunked(cols).forEach { row ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        row.forEach { term ->
                                            val isSelected = selectedCatalogTerm == term &&
                                                (activity == ElectionCustomTermResolver.matchBuiltInActivity(term) ||
                                                    (activity == ElectionActivity.CUSTOM && customActivityInput == term))
                                            Surface(
                                                onClick = {
                                                    change {
                                                        selectedCatalogTerm = term
                                                        val builtIn = ElectionCustomTermResolver.matchBuiltInActivity(term)
                                                        if (builtIn != null) {
                                                            activityName = builtIn.name
                                                            customActivityInput = ""
                                                        } else {
                                                            activityName = ElectionActivity.CUSTOM.name
                                                            customActivityInput = term
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                                contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                            ) {
                                                Text(
                                                    text = term,
                                                    fontSize = if (isEn) 11.5.sp else 12.sp,
                                                    lineHeight = if (isEn) 14.sp else 16.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = if (isEn) 2 else 1,
                                                    softWrap = isEn,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            horizontal = if (isEn) 8.dp else 4.dp,
                                                            vertical = 8.dp,
                                                        ),
                                                )
                                            }
                                        }
                                        repeat(cols - row.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        if (isCustomTab && activity == ElectionActivity.CUSTOM) {
                            val autoResolvedTerm = remember(customActivityInput) {
                                ElectionCustomTermResolver.resolve(customActivityInput)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = customActivityInput,
                                        onValueChange = { next ->
                                            change { customActivityInput = next.take(16) }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("election_custom_input"),
                                        label = { Text("输入自定义事项", maxLines = 1, softWrap = false) },
                                        placeholder = { Text("如：提车、领证、理发、上梁、入学", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        singleLine = true,
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ElectionCustomTermResolver.QUICK_SUGGESTIONS.forEach { suggestion ->
                                            val chosen = customActivityInput.trim() == suggestion
                                            Surface(
                                                onClick = { change { customActivityInput = suggestion } },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    width = 0.8.dp,
                                                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                            ) {
                                                Text(
                                                    text = suggestion,
                                                    fontSize = 11.sp,
                                                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                    }
                                    if (autoResolvedTerm != null) {
                                        Text(
                                            text = "对应传统黄历宜忌词：$autoResolvedTerm",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    } else if (customActivityInput.isNotBlank()) {
                                        Text(
                                            text = "请选择参照的传统宜忌类别：",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            ElectionCustomTermResolver.FALLBACK_CLASSICAL_TERMS.forEach { (termKey, desc) ->
                                                val chosen = customFallbackTerm == termKey
                                                FilterChip(
                                                    selected = chosen,
                                                    onClick = { change { customFallbackTerm = termKey } },
                                                    label = { Text(desc, fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("日期范围", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(!useLunarRangePicker, { useLunarRangePicker = false }, label = { Text("按公历", fontSize = 12.sp) })
                                FilterChip(useLunarRangePicker, { useLunarRangePicker = true }, label = { Text("按农历", fontSize = 12.sp) })
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { datePicker = "start" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$startDate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(NoteBatchGenerator.formatLunarShort(startDate), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            OutlinedButton(
                                onClick = { datePicker = "end" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$endDate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(NoteBatchGenerator.formatLunarShort(endDate), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30L, 90L).forEach { days ->
                                FilterChip(endDay - startDay == days - 1, { change { endDay = (startDay + days - 1).coerceAtMost(ElectionMaxDate.toEpochDay()) } }, label = { Text("${days}天") })
                            }
                        }
                        Text("可用时段", style = MaterialTheme.typography.titleMedium)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("全天", "白天 7—21时", "9—18时").forEachIndexed { index, label ->
                                FilterChip(timeMode == index, { change { timeMode = index } }, label = { Text(label) })
                            }
                        }
                        ElectionSwitch("只看周末", weekends) { change { weekends = it } }
                        HorizontalDivider()
                        Text("出生命盘对照（可选）", style = MaterialTheme.typography.titleMedium)
                        Text(if (personalBazi == null) "不选则按通用黄历筛选；最多选两人，婚嫁可对照双方。" else "已提供我的出生资料，可切换通用黄历或选择其他命盘；最多两人。", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        if (availableBazi.isEmpty()) Text("在“我的”设置出生资料，或在八字排盘中收藏出生信息，即可在这里调用。", fontSize = 12.sp)
                        else {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(participantIds.isEmpty(), { change { participantIds = emptyList() } }, label = { Text("通用黄历") })
                                availableBazi.forEach { saved ->
                                    FilterChip(saved.id in participantIds, {
                                        change {
                                            participantIds = if (saved.id in participantIds) participantIds - saved.id
                                            else (participantIds + saved.id).takeLast(2)
                                        }
                                    }, label = {
                                        val lang = LocalAppLanguage.current
                                        Column {
                                            androidx.compose.material3.Text(
                                                text = AppLocalization.localizePersonLabel(saved.label, lang),
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text("${saved.birthDate} ${"%02d:%02d".format(saved.birthHour, saved.birthMinute)}", fontSize = 10.sp, maxLines = 1, softWrap = false)
                                        }
                                    })
                                }
                            }
                        }
                        if (participants.isNotEmpty()) {
                            ElectionSwitch("排除冲所选命盘年支、日支的时段", excludeClashes) { change { excludeClashes = it } }
                            Text("个人对照显示十神和冲合关系；优先级以事项宜忌为主。", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inputError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(onClick = {
                            val time = when (timeMode) { 0 -> 0 to 24; 1 -> 7 to 21; else -> 9 to 18 }
                            val customTrimmed = customActivityInput.trim()
                            if (activity == ElectionActivity.CUSTOM && customTrimmed.isBlank()) {
                                inputError = "请输入自定义事项名称"
                                return@Button
                            }
                            val resolvedCustomTerm = if (activity == ElectionActivity.CUSTOM) {
                                ElectionCustomTermResolver.resolve(customTrimmed) ?: customFallbackTerm
                            } else {
                                ""
                            }
                            runCatching {
                                ElectionRequest(
                                    activity = activity,
                                    startDate = startDate,
                                    endDate = endDate,
                                    weekendsOnly = weekends,
                                    startHour = time.first,
                                    endHour = time.second,
                                    participants = participants,
                                    excludePersonalClashes = excludeClashes,
                                    customTitle = if (activity == ElectionActivity.CUSTOM) customTrimmed else "",
                                    customTerm = resolvedCustomTerm,
                                )
                            }
                                .onSuccess { inputError = null; vm.search(it) }
                                .onFailure { inputError = it.message }
                        }, enabled = !state.loading, modifier = Modifier.fillMaxWidth().testTag("election_search")) { Text("开始择日") }
                    }
                }
            }
            if (state.loading) item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("正在筛选 ${state.completed}/${state.total} 天", modifier = Modifier.weight(1f))
                        TextButton(onClick = vm::clear) { Text("取消") }
                    }
                }
            }
            state.error?.let { error -> item { ElectionMessage("筛选未完成", error) } }
            val result = state.result
            if (result != null) {
                val preferred = result.days.count { it.grade == ElectionGrade.PREFERRED }
                val alternatives = result.days.count { it.grade == ElectionGrade.ALTERNATIVE }
                val displayed = result.days.filter { showExcluded || it.grade in setOf(ElectionGrade.PREFERRED, ElectionGrade.ALTERNATIVE) }
                item {
                    Column(Modifier.testTag("election_results"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${result.request.effectiveTitle} · 筛选结果", style = MaterialTheme.typography.titleLarge)
                        Text("优先 $preferred 天 · 备选 $alternatives 天 · 扫描 ${result.scannedDays} 天")
                        Text(
                            text = "评级标准：同时满足「日宜 + 时宜 + 黄道吉时 + 不冲命盘」为优先；不犯忌但少一项以上为备选。",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${result.request.startDate}（${NoteBatchGenerator.formatLunarShort(result.request.startDate)}）至 ${result.request.endDate}（${NoteBatchGenerator.formatLunarShort(result.request.endDate)}）· 北京时间",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ElectionSwitch("显示资料不足及未入选的日期、时段", showExcluded) { showExcluded = it }
                    }
                }
                if (displayed.isEmpty()) item { ElectionMessage("暂无符合条件的日期", "可以查看未入选原因，或调整事项、日期范围与可用时段。") }
                items(displayed, key = { "day:${it.date}" }) { day ->
                    ElectionDayCard(day, showExcluded) { slot ->
                        val actKey = if (result.request.customTitle.isNotBlank()) {
                            "${result.request.activity.name}(${result.request.effectiveTitle}|${result.request.effectiveTerm})"
                        } else {
                            result.request.activity.name
                        }
                        selected = SavedElection(
                            id = "$actKey:${slot.id}:${result.request.participants.map { it.id }.sorted().joinToString(";")}:${result.ruleVersion}",
                            activity = result.request.activity,
                            participants = result.request.participants.map { "${it.label} · ${it.birthDate}" },
                            slot = slot,
                            ruleVersion = result.ruleVersion,
                            customTitle = result.request.customTitle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ElectionSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, modifier = Modifier.weight(1f), fontSize = 13.sp)
        Switch(checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ElectionMessage(title: String, text: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold); Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ElectionDayCard(day: ElectionDayResult, showExcluded: Boolean, onSlot: (ElectionSlot) -> Unit) {
    val slots = day.slots.filter { showExcluded || it.grade in setOf(ElectionGrade.PREFERRED, ElectionGrade.ALTERNATIVE) }
    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val lunarDayLabel = day.slots.first().lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(day.date) }
            Text(
                text = day.date.format(DateTimeFormatter.ofPattern("yyyy年M月d日 E", java.util.Locale.CHINA)),
                style = MaterialTheme.typography.titleLarge,
            )
            GanzhiText("$lunarDayLabel · 日柱 ${day.slots.map { it.pillars[2] }.distinct().joinToString(" / ")}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(day.grade.displayName, color = gradeColor(day.grade), fontWeight = FontWeight.Bold)
            slots.forEach { slot ->
                OutlinedCard(onClick = { onSlot(slot) }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, gradeColor(slot.grade).copy(alpha = 0.3f))) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        GanzhiText("${timeRange(slot)}  ${slot.pillars[3]}时", fontWeight = FontWeight.Bold)
                        Text("${slot.grade.displayName} · 日${slot.dayVerdict.displayName} / 时${slot.hourVerdict.displayName} · ${slot.deity}", fontSize = 12.sp, color = gradeColor(slot.grade))
                        Text("查看依据与排盘 ›", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ElectionDetailSheet(
    saved: SavedElection,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDay: () -> Unit,
    onSaveToNotes: () -> Unit,
    onCalendar: () -> Unit,
    onDismiss: () -> Unit,
) {
    val slot = saved.slot
    val solarDate = slot.start.toLocalDate()
    val lunarLabel = slot.lunarText.ifBlank { NoteBatchGenerator.formatLunarShort(solarDate) }
    val blockUpwardSheetJitter = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
                if (available.y < 0f) Offset(0f, available.y) else Offset.Zero

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
                if (available.y < 0f) Velocity(0f, available.y) else Velocity.Zero
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f).navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${saved.effectiveTitle} · 时段依据", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onDismiss) { Text("关闭") }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .nestedScroll(blockUpwardSheetJitter)
                    .testTag("election_detail"),
                contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Text("阳历：$solarDate  ${timeRange(slot)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("农历：$lunarLabel", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text(slot.grade.displayName, color = gradeColor(slot.grade), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    val gradeReason = remember(slot) { buildElectionGradeExplanation(slot) }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = gradeColor(slot.grade).copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, gradeColor(slot.grade).copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = gradeReason.first,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = gradeColor(slot.grade),
                            )
                            Text(
                                text = gradeReason.second,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        slot.pillars.forEachIndexed { index, pillar ->
                            Surface(Modifier.weight(1f), color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                                Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(listOf("年柱", "月柱", "日柱", "时柱")[index], fontSize = 12.sp)
                                    BaziGlyphText(pillar.take(1), color = fiveElementColor(pillar.take(1)), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    BaziGlyphText(pillar.takeLast(1), color = fiveElementColor(pillar.takeLast(1)), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onToggleFavorite, Modifier.weight(1f)) { Text(if (isFavorite) "取消收藏" else "收藏时段") }
                            OutlinedButton(onOpenDay, Modifier.weight(1f)) { Text("查看当日黄历") }
                        }
                        OutlinedButton(onSaveToNotes, Modifier.fillMaxWidth()) { Text("保存到记事（含阳历+农历）") }
                        if (slot.grade == ElectionGrade.PREFERRED || slot.grade == ElectionGrade.ALTERNATIVE) {
                            Button(onCalendar, Modifier.fillMaxWidth()) { Text("添加到系统日历（阳历+农历）") }
                            Text("在日历中选择提醒时间并确认保存。", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                items(slot.evidence) { evidence ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(evidence.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(evidence.detail, fontSize = 14.sp)
                        Text("${evidence.source} · ${evidence.ruleId}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (slot.personalNotes.isNotEmpty()) {
                    item { Text("所选命盘关系对照", style = MaterialTheme.typography.titleMedium) }
                    items(slot.personalNotes) { Text(it, fontSize = 13.sp) }
                }
                item { Text("规则版本 ${saved.ruleVersion}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ElectionDatePicker(
    initial: LocalDate,
    initialLunarMode: Boolean,
    onDismiss: () -> Unit,
    onDate: (LocalDate, Boolean) -> Unit,
) {
    var lunarMode by remember { mutableStateOf(initialLunarMode) }
    val initLunar = remember(initial) {
        runCatching { BirthProfileCalendar.fromSolar(initial, BirthCalendarType.LUNAR) }
            .getOrElse { BirthDateInput(BirthCalendarType.LUNAR, initial.year, 1, 1, false) }
    }
    var lunarYear by remember(initial) { mutableIntStateOf(initLunar.year) }
    var lunarSignedMonth by remember(initial) {
        mutableIntStateOf(if (initLunar.isLeapMonth) -initLunar.month else initLunar.month)
    }
    var lunarDay by remember(initial) { mutableIntStateOf(initLunar.day) }

    if (!lunarMode) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = initial.coerceIn(ElectionMinDate, ElectionMaxDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            yearRange = 1900..2100,
        )
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate(), false)
                        }
                    },
                    enabled = state.selectedDateMillis != null,
                ) { Text("确定") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { lunarMode = true }) { Text("切换农历") }
                    TextButton(onDismiss) { Text("取消") }
                }
            },
        ) { DatePicker(state) }
    } else {
        val lunarMonths = remember(lunarYear) {
            runCatching { BirthProfileCalendar.months(BirthCalendarType.LUNAR, lunarYear) }.getOrElse { (1..12).toList() }
        }
        val safeMonth = if (lunarSignedMonth in lunarMonths) lunarSignedMonth else {
            val absM = kotlin.math.abs(lunarSignedMonth)
            if (absM in lunarMonths) absM else lunarMonths.first()
        }
        val dayCount = remember(lunarYear, safeMonth) {
            runCatching { BirthProfileCalendar.dayCount(BirthCalendarType.LUNAR, lunarYear, safeMonth) }.getOrDefault(29)
        }
        val safeDay = lunarDay.coerceIn(1, dayCount)
        val resolvedSolar = remember(lunarYear, safeMonth, safeDay) {
            runCatching {
                BirthProfileCalendar.toSolar(
                    BirthDateInput(BirthCalendarType.LUNAR, lunarYear, kotlin.math.abs(safeMonth), safeDay, safeMonth < 0),
                )
            }.getOrDefault(initial)
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("选择农历日期", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { lunarMode = false }) { Text("切换公历") }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (lunarYear > 1900) lunarYear-- }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "上一年")
                        }
                        Text("农历 ${lunarYear} 年", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (lunarYear < 2099) lunarYear++ }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "下一年")
                        }
                    }
                    Text("选择农历月份", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(lunarMonths) { sm ->
                            FilterChip(
                                selected = safeMonth == sm,
                                onClick = { lunarSignedMonth = sm },
                                label = { Text(BirthProfileCalendar.monthLabel(BirthCalendarType.LUNAR, sm)) },
                            )
                        }
                    }
                    Text("选择农历日期", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..dayCount).toList()) { d ->
                            FilterChip(
                                selected = safeDay == d,
                                onClick = { lunarDay = d },
                                label = { Text(BirthProfileCalendar.dayLabel(BirthCalendarType.LUNAR, d)) },
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "农历 ${lunarYear}年${BirthProfileCalendar.monthLabel(BirthCalendarType.LUNAR, safeMonth)}${BirthProfileCalendar.dayLabel(BirthCalendarType.LUNAR, safeDay)}\n对应阳历：$resolvedSolar",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onDate(resolvedSolar, true) }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("取消") }
            },
        )
    }
}

@Composable
private fun gradeColor(grade: ElectionGrade) = when (grade) {
    ElectionGrade.PREFERRED -> MaterialTheme.colorScheme.secondary
    ElectionGrade.ALTERNATIVE -> MaterialTheme.colorScheme.primary
    ElectionGrade.INSUFFICIENT -> MaterialTheme.colorScheme.onSurfaceVariant
    ElectionGrade.REJECTED -> MaterialTheme.colorScheme.error
}

private fun buildElectionGradeExplanation(slot: ElectionSlot): Pair<String, String> {
    val hasPersonalClash = slot.personalNotes.any { it.contains("冲") }
    return when (slot.grade) {
        ElectionGrade.PREFERRED -> {
            "为什么是「${slot.grade.displayName}」？" to
                "同时满足 4 项吉格：✓ 当日宜此事 · ✓ 此时辰宜此事 · ✓ 黄道吉时（${slot.deity}）· ✓ 无个人命盘相冲。"
        }
        ElectionGrade.ALTERNATIVE -> {
            val gaps = buildList {
                if (slot.dayVerdict != ElectionVerdict.SUITABLE) add("当日宜忌为「${slot.dayVerdict.displayName}」（未明确列宜）")
                if (slot.hourVerdict != ElectionVerdict.SUITABLE) add("此时辰宜忌为「${slot.hourVerdict.displayName}」（未明确列宜）")
                if (!slot.yellowPath) add("此时辰为黑道值神（${slot.deity}），非黄道吉时")
                if (hasPersonalClash) add("与所选个人命盘存在地支相冲")
            }
            val detail = if (gaps.isEmpty()) {
                "日时均不犯忌，可作为备选时段使用。"
            } else {
                "日时均不犯忌，可作为备选；未列为「优先」是因为：${gaps.joinToString("；")}。"
            }
            "为什么是「${slot.grade.displayName}」？" to detail
        }
        ElectionGrade.INSUFFICIENT -> {
            "为什么是「${slot.grade.displayName}」？" to
                "当日与该时辰的传统通书均未收录该事项的明确宜忌条目，建议优先选择明确列「宜」的时段。"
        }
        ElectionGrade.REJECTED -> {
            val reasons = buildList {
                if (slot.dayVerdict == ElectionVerdict.AVOID) add("当日明确忌此事")
                if (slot.hourVerdict == ElectionVerdict.AVOID) add("此时辰明确忌此事")
                if (hasPersonalClash) add("与所选个人命盘相冲且已开启排除")
            }
            "为什么「${slot.grade.displayName}」？" to
                (if (reasons.isEmpty()) "该时段不符合所选筛选条件。" else "触发排除项：${reasons.joinToString("；")}。")
        }
    }
}

private fun timeRange(slot: ElectionSlot): String {
    fun clock(time: LocalDateTime) = time.format(DateTimeFormatter.ofPattern(if (time.second == 0) "HH:mm" else "HH:mm:ss"))
    val end = if (slot.endExclusive.toLocalDate() == slot.start.toLocalDate()) clock(slot.endExclusive) else "次日${clock(slot.endExclusive)}"
    return "${clock(slot.start)}—$end"
}

private val ChinaZone = ZoneId.of("Asia/Shanghai")
private val ElectionMinDate = LocalDate.of(1900, 1, 1)
private val ElectionMaxDate = LocalDate.of(2100, 12, 31)
