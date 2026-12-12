package com.example.huangli.ui.events

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.huangli.data.local.EventAnalysisArchive
import com.example.huangli.data.real.events.DirectForecast
import com.example.huangli.data.real.events.DirectForecastEngine
import com.example.huangli.data.real.events.DirectForecastTone
import com.example.huangli.data.real.events.LifeEventEngine
import com.example.huangli.data.real.events.MonthForecastHighlight
import com.example.huangli.data.real.events.MarriageContext
import com.example.huangli.data.real.events.EventNarrator
import com.example.huangli.data.real.events.TopicMonthHighlights
import com.example.huangli.data.real.events.TopicYearHighlights
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.domain.model.*
import com.example.huangli.ui.common.GanzhiText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun LifeTrajectoryScreen(
    request: BaziRequest,
    contentPadding: PaddingValues,
    marriageContext: MarriageContext = MarriageContext(),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val vm: LifeTrajectoryViewModel = viewModel(factory = remember { viewModelFactory { initializer { LifeTrajectoryViewModel(LifeEventEngine(), EventAnalysisArchive(context.applicationContext)) } } })
    val state by vm.state.collectAsStateWithLifecycle()
    var page by rememberSaveable(request) { mutableStateOf("life") }
    var selectedTopicName by rememberSaveable(request) { mutableStateOf<String?>(null) }
    val selectedTopic = selectedTopicName?.let { EventTopic.valueOf(it) }
    var selectedYear by rememberSaveable(request) { mutableIntStateOf(LocalDate.now().year) }
    var selectedMonth by rememberSaveable(request) { mutableIntStateOf(0) }
    var selectedDecade by rememberSaveable(request) { mutableIntStateOf(-1) }
    LaunchedEffect(request) {
        selectedTopicName = null
        page = "life"
        vm.reset(request)
    }
    fun back() {
        page = when (page) { "month" -> "months"; "months" -> "year"; "year" -> if (selectedDecade >= 0) "decade" else "life"; "decade", "natal" -> "life"; else -> { onBack(); "life" } }
    }
    BackHandler(enabled = page != "life", onBack = ::back)
    val life = state.life
    val point = life?.years?.firstOrNull { it.year == selectedYear } ?: life?.years?.firstOrNull()
    val yearFourStrike = remember(life, point) {
        if (life == null || point == null) null else {
            val natalYearBranch = life.natal.snapshot.pillars.first().pillar.takeLast(1)
            val annualBranch = point.analysis.segments.firstOrNull()?.stage?.snapshot?.pillars
                ?.firstOrNull { it.layer == EventLayer.YEAR }?.pillar?.takeLast(1).orEmpty()
            TraditionalPersonalRuleEngine.fourStrike(natalYearBranch, annualBranch, "")
        }
    }
    val months = point?.let { state.months[it.year] }
    val lifeHighlights = remember(life, selectedTopic, marriageContext) {
        if (life != null && selectedTopic != null) DirectForecastEngine.topicLifeHighlights(life, selectedTopic, marriageContext = marriageContext) else null
    }
    val monthHighlights = remember(months, point?.year, selectedTopic, marriageContext) {
        if (months != null && selectedTopic != null) DirectForecastEngine.topicMonthHighlights(months, selectedTopic, marriageContext = marriageContext, periodYear = point?.year) else null
    }
    LaunchedEffect(page, point?.year) {
        if (page == "year" && point != null && months == null) vm.months(point.year)
    }
    val titles = mapOf("life" to "人生分析", "natal" to "出生八字怎么看", "decade" to "这步大运怎么看", "year" to "这一年怎么看", "months" to "12个节气月", "month" to "这个月怎么看")
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("life_trajectory_screen"),
        contentPadding = PaddingValues(16.dp, contentPadding.calculateTopPadding() + 10.dp, 16.dp, contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(::back) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "返回上一层") }
                Column {
                    Text(titles.getValue(page), style = MaterialTheme.typography.headlineSmall)
                    Text("${request.birthDate} ${"%02d:%02d".format(request.birthHour, request.birthMinute)} · ${request.gender.displayName}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (page == "life") item {
            TopicSelector(selectedTopic) { topic ->
                selectedTopicName = topic.name
                selectedYear = LocalDate.now().year
                selectedMonth = 0
                selectedDecade = -1
                vm.load(request, topic)
            }
        }
        if (state.loading) item {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("正在计算${state.topic?.displayName.orEmpty()} ${state.progress}/${state.total}")
            TextButton(vm::cancel) { Text("取消计算") }
        }
        state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        if (!state.loading && life == null) item {
            if (selectedTopic == null) {
                Text("请选择一个主题。应用只计算你选中的财运、官运、婚姻或桃花，不会一次把全部人生走势都排出来。")
            } else {
                Button({ vm.load(request, selectedTopic) }) { Text("重新测算${selectedTopic.displayName}") }
            }
        }
        if (life != null && selectedTopic != null) {
            if (page == "life") {
                item {
                    Text("${life.years.first().age}—${life.years.last().age}虚岁 · ${selectedTopic.displayName}走势", style = MaterialTheme.typography.titleLarge)
                    LifeLineChart(life.years, selectedTopic) { year -> selectedYear = year; selectedDecade = -1; page = "year" }
                    Text("点击曲线上的年龄进入该年；虚岁按立春干支年计算。", style = MaterialTheme.typography.bodySmall)
                }
                lifeHighlights?.let { highlights ->
                    item {
                        TopicLifeHighlightsCard(highlights, selectedTopic, marriageContext.status == MarriageStatus.MARRIED) { year ->
                            selectedYear = year
                            selectedDecade = -1
                            page = "year"
                        }
                    }
                }
                item { OutlinedButton({ page = "natal" }, Modifier.fillMaxWidth()) { Text("查看原局 · ${selectedTopic.displayName}基础") } }
                item { Text("按大运查看", style = MaterialTheme.typography.titleLarge) }
                items(life.visibleDecadeIndices()) { index ->
                    val decade = life.decades[index]
                    val years = life.yearsInDecade(index)
                    OutlinedCard(onClick = { selectedDecade = index; page = "decade" }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            GanzhiText("${decade.pillar}大运 · 查看${years.first().age}—${years.last().age}虚岁", fontWeight = FontWeight.Bold)
                            DirectReadingSummary(decade.stage.reports, EventLayer.DECADE, marriageContext)
                        }
                    }
                }
                item { Text("按年份查看", style = MaterialTheme.typography.titleLarge) }
                items(life.years, key = { it.year }) { year -> YearRow(year, selectedTopic, marriageContext) { selectedYear = year.year; selectedDecade = -1; page = "year" } }
            }
            if (page == "natal") {
                item { SnapshotCard(life.natal.snapshot) }
                items(life.natal.reports) { EventReportCard(it) }
            }
            if (page == "decade" && selectedDecade in life.decades.indices) {
                val decade = life.decades[selectedDecade]
                val years = life.yearsInDecade(selectedDecade)
                item { GanzhiText("${decade.pillar}大运 · ${years.first().age}—${years.last().age}虚岁\n本次查看 ${maxOf(decade.start, years.first().analysis.start).format(ExactTime)}\n至 ${minOf(decade.endExclusive, years.last().analysis.endExclusive).format(ExactTime)}", style = MaterialTheme.typography.titleMedium) }
                item { SnapshotCard(decade.stage.snapshot) }
                items(decade.stage.reports) { EventReportCard(it) }
                item { Text("这步大运里的年份", style = MaterialTheme.typography.titleMedium) }
                items(years) { year -> YearRow(year, selectedTopic, marriageContext) { selectedYear = year.year; page = "year" } }
            }
            if (page == "year" && point != null) {
                item { PeriodHeader(point.analysis) }
                yearFourStrike?.let { match ->
                    item {
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.errorContainer) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(match.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text(match.message, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text("依据：${match.evidence}。传统神煞提示不等于现实中必然发生灾祸。", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
                            }
                        }
                    }
                }
                items(point.analysis.reports) { DirectForecastCard(DirectForecastEngine.forecast(it, EventLayer.YEAR, marriageContext, point.year)) }
                if (state.monthlyLoading && months == null) item {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("正在查 ${point.year} 年${selectedTopic.displayName}的具体节气月…", style = MaterialTheme.typography.bodySmall)
                }
                if (monthHighlights != null) item {
                    TopicMonthHighlightsCard(monthHighlights, selectedTopic, marriageContext.status == MarriageStatus.MARRIED) { index ->
                        selectedMonth = index
                        page = "month"
                    }
                }
                if (months != null) item {
                    OutlinedButton({ page = "months" }, Modifier.fillMaxWidth().testTag("open_event_months")) {
                        Text("查看 ${point.year} 年全部12个节气月")
                    }
                }
                items(point.analysis.segments) { segment -> SegmentCard(segment, point.analysis.segments.size > 1) }
            }
            if (page == "months" && point != null) {
                item { Text("${point.year}年 · 立春起寅月，至次年立春", style = MaterialTheme.typography.titleMedium) }
                if (state.monthlyLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("正在计算12个节气月…") }
                if (months == null && !state.monthlyLoading) item { Button({ vm.months(point.year) }) { Text("重新计算流月") } }
                items(months?.indices?.toList().orEmpty()) { index ->
                    val month = months!![index]
                    OutlinedCard(onClick = { selectedMonth = index; page = "month" }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GanzhiText(month.label, fontWeight = FontWeight.Bold)
                            Text("${month.start.format(ShortTime)} 至 ${month.endExclusive.format(ShortTime)}", fontSize = 12.sp)
                            DirectReadingSummary(month.reports, EventLayer.MONTH, marriageContext, point.year)
                        }
                    }
                }
            }
            if (page == "month" && months != null && selectedMonth in months.indices) {
                val month = months[selectedMonth]
                item { PeriodHeader(month) }
                items(month.reports) { DirectForecastCard(DirectForecastEngine.forecast(it, EventLayer.MONTH, marriageContext, point.year)) }
                items(month.segments) { SegmentCard(it, month.segments.size > 1) }
            }
            item { Text("重点年和节气月来自命盘规则的应期判断，用于传统命理参考，不保证现实结果。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun TopicSelector(selected: EventTopic?, onSelect: (EventTopic) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("选择测算内容", style = MaterialTheme.typography.titleLarge)
        listOf(
            listOf(EventTopic.WEALTH, EventTopic.CAREER),
            listOf(EventTopic.MARRIAGE, EventTopic.ROMANCE),
        ).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { topic ->
                    if (selected == topic) {
                        Button({ onSelect(topic) }, Modifier.weight(1f).testTag("life_topic_${topic.name.lowercase()}")) {
                            Text(topic.displayName)
                        }
                    } else {
                        OutlinedButton({ onSelect(topic) }, Modifier.weight(1f).testTag("life_topic_${topic.name.lowercase()}")) {
                            Text(topic.displayName)
                        }
                    }
                }
            }
        }
        Text("选择后只计算该主题的20—60岁走势、重点年和节气月。", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun LifeLineChart(years: List<LifeYearPoint>, topic: EventTopic = EventTopic.WEALTH, onYear: (Int) -> Unit) {
    if (years.isEmpty()) return
    val lineColor = when (topic) {
        EventTopic.WEALTH -> MaterialTheme.colorScheme.tertiary
        EventTopic.CAREER -> MaterialTheme.colorScheme.primary
        EventTopic.MARRIAGE -> MaterialTheme.colorScheme.secondary
        EventTopic.ROMANCE -> Color(0xFFD16A9C)
    }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    Text("● ${topic.displayName}", color = lineColor, fontWeight = FontWeight.Bold)
    Row(Modifier.padding(top = 12.dp)) {
        Column(Modifier.height(200.dp).width(if (LocalAppLanguage.current == ResolvedLanguage.EN) 54.dp else 42.dp), verticalArrangement = Arrangement.SpaceBetween) { listOf("较有利", "一般", "需留意").forEach { Text(it, fontSize = 10.sp, maxLines = 1, softWrap = false) } }
        Column(Modifier.weight(1f)) {
            Canvas(Modifier.fillMaxWidth().height(200.dp).testTag("life_curves").pointerInput(years) {
                detectTapGestures { point ->
                    val index = ((point.x / size.width).coerceIn(0f, 1f) * (years.size - 1)).roundToInt()
                    onYear(years[index].year)
                }
            }) {
                listOf(0f, 0.5f, 1f).forEach { y -> drawLine(gridColor, Offset(0f, size.height * y), Offset(size.width, size.height * y)) }
                val path = Path()
                years.forEachIndexed { index, point ->
                    val x = index.toFloat() / (years.size - 1).coerceAtLeast(1) * size.width
                    val y = size.height * (1 - point.analysis.report(topic).compositeScore.toFloat() / 100f)
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, lineColor, style = Stroke(width = 2.dp.toPx()))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(0f, 0.25f, 0.5f, 0.75f, 1f).map { years[(it * years.lastIndex).roundToInt()].age }.distinct().forEach { Text("${it}岁", fontSize = 10.sp) }
            }
        }
    }
}

@Composable
private fun YearRow(point: LifeYearPoint, topic: EventTopic, marriageContext: MarriageContext, onClick: () -> Unit) {
    OutlinedCard(onClick, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text("${point.age}虚岁 · ${point.year}年  ›", fontWeight = FontWeight.Bold)
            DirectReadingSummary(listOf(point.analysis.report(topic)), EventLayer.YEAR, marriageContext, point.year)
        }
    }
}

@Composable
private fun DirectReadingSummary(
    reports: List<EventReport>,
    layer: EventLayer,
    marriageContext: MarriageContext = MarriageContext(),
    periodYear: Int? = null,
) {
    val forecasts = remember(reports, layer, marriageContext, periodYear) {
        reports.map { DirectForecastEngine.forecast(it, layer, marriageContext, periodYear) }
    }
    val important = forecasts.filter { it.tone != DirectForecastTone.QUIET }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 8.dp)) {
        if (important.isEmpty()) Text("这一层没有形成${reports.firstOrNull()?.eventType?.displayName.orEmpty()}重点应期。", style = MaterialTheme.typography.bodyMedium)
        important.forEach { result -> Text("${result.topic.displayName}：${result.headline}", style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun TopicLifeHighlightsCard(highlights: TopicYearHighlights, topic: EventTopic, married: Boolean, onYear: (Int) -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("直接看${topic.displayName}重点年份", style = MaterialTheme.typography.titleLarge)
            Text("先看哪年，再点进去看具体节气月。", style = MaterialTheme.typography.bodySmall)
            val headings = topicHighlightLabels(topic, married)
            YearHighlightSection(headings.first, highlights.opportunities, headings.third, onYear)
            YearHighlightSection(headings.second, highlights.cautions, headings.fourth, onYear)
        }
    }
}

@Composable
private fun YearHighlightSection(
    heading: String,
    highlights: List<com.example.huangli.data.real.events.YearForecastHighlight>,
    emptyText: String,
    onYear: (Int) -> Unit,
) {
    Text(heading, fontWeight = FontWeight.Bold)
    if (highlights.isEmpty()) {
        Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        highlights.forEach { highlight ->
            Surface(
                onClick = { onYear(highlight.point.year) },
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${highlight.point.year}年 · ${highlight.point.age}虚岁 · ${highlight.title}  ›", fontWeight = FontWeight.Medium)
                    Text(highlight.detail, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun TopicMonthHighlightsCard(highlights: TopicMonthHighlights, topic: EventTopic, married: Boolean, onMonth: (Int) -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("这一年具体看哪些${topic.displayName}月份", style = MaterialTheme.typography.titleLarge)
            val headings = topicHighlightLabels(topic, married)
            MonthHighlightSection(headings.first, highlights.opportunities, headings.third.replace("年", "节气月"), onMonth)
            MonthHighlightSection(headings.second, highlights.cautions, headings.fourth.replace("年", "节气月"), onMonth)
        }
    }
}

private data class TopicHighlightLabels(val first: String, val second: String, val third: String, val fourth: String)

private fun topicHighlightLabels(topic: EventTopic, married: Boolean): TopicHighlightLabels = when (topic) {
    EventTopic.WEALTH -> TopicHighlightLabels("进财机会", "防破财", "未找到进财条件同时到齐的重点年", "未找到明显破财高风险年")
    EventTopic.CAREER -> TopicHighlightLabels("职位发展机会", "工作与职位压力", "未找到职位发展条件集中的重点年", "未找到明显官运压力年")
    EventTopic.MARRIAGE -> TopicHighlightLabels(if (married) "夫妻关系有利应期" else "结婚应期", "关系变化需留意", if (married) "未找到夫妻关系得到明显支持的重点年" else "未找到结婚信号集中的重点年", "未找到关系压力明显的重点年")
    EventTopic.ROMANCE -> TopicHighlightLabels("正缘或社交桃花", "复杂桃花", "未找到流年直接带入的有利桃花年", "未找到复杂桃花明显的重点年")
}

@Composable
private fun MonthHighlightSection(heading: String, highlights: List<MonthForecastHighlight>, emptyText: String, onMonth: (Int) -> Unit) {
    Text(heading, fontWeight = FontWeight.Bold)
    if (highlights.isEmpty()) {
        Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        highlights.forEach { highlight ->
            Surface(
                onClick = { onMonth(highlight.index) },
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    GanzhiText("${highlight.period.label} · ${highlight.title}  ›", fontWeight = FontWeight.Medium)
                    Text("${highlight.period.start.format(ShortTime)} 至 ${highlight.period.endExclusive.format(ShortTime)}", style = MaterialTheme.typography.bodySmall)
                    Text(highlight.detail, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun DirectForecastCard(forecast: DirectForecast) {
    var expanded by rememberSaveable(forecast) { mutableStateOf(false) }
    val emphasis = when (forecast.tone) {
        DirectForecastTone.GOOD -> MaterialTheme.colorScheme.primary
        DirectForecastTone.WARNING -> MaterialTheme.colorScheme.error
        DirectForecastTone.MIXED -> MaterialTheme.colorScheme.tertiary
        DirectForecastTone.QUIET -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(forecast.topic.displayName, style = MaterialTheme.typography.titleLarge)
            Text(forecast.headline, fontWeight = FontWeight.Bold, color = emphasis)
            Text(forecast.detail, style = MaterialTheme.typography.bodyMedium)
            if (forecast.reasons.isNotEmpty()) {
                TextButton({ expanded = !expanded }) { Text(if (expanded) "收起命盘原因" else "为什么这样判断") }
                if (expanded) forecast.reasons.forEach { reason ->
                    HorizontalDivider()
                    Text(reason, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun PeriodHeader(period: EventPeriodAnalysis) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        GanzhiText(period.label, style = MaterialTheme.typography.titleLarge)
        Text("${period.start.format(ExactTime)}\n至 ${period.endExclusive.format(ExactTime)}", fontSize = 12.sp)
        if (period.segments.size > 1) Text("这段时间会换大运，前后情况不完全一样，下面可以分开看。", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun EventReportCard(report: EventReport) {
    var expanded by rememberSaveable(report) { mutableStateOf(false) }
    val reading = remember(report) { EventNarrator.read(report) }
    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(report.eventType.displayName, style = MaterialTheme.typography.titleLarge)
            Text(reading.headline, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            reading.opportunities.firstOrNull()?.let {
                Text("可以留意", fontWeight = FontWeight.Medium)
                Text(it.text, style = MaterialTheme.typography.bodyMedium)
            }
            reading.cautions.firstOrNull()?.let {
                Text("要注意", fontWeight = FontWeight.Medium)
                Text(it.text, style = MaterialTheme.typography.bodyMedium)
            }
            TextButton({ expanded = !expanded }) { Text(if (expanded) "收起原因" else "为什么这样说") }
            if (expanded) {
                if (reading.reasons.isEmpty()) Text("当前没有足够的具体线索，不作进一步判断。")
                reading.reasons.forEach { reason ->
                    HorizontalDivider()
                    Text(reason.text, style = MaterialTheme.typography.bodyMedium)
                    reason.sources.forEach { Text("对应命盘：$it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
private fun SegmentCard(segment: TimedEventStage, showSeparateReading: Boolean) {
    var expanded by rememberSaveable(segment) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GanzhiText("这段时间的命盘 · ${segment.decadeLabel}\n${segment.start.format(ExactTime)} 至 ${segment.endExclusive.format(ExactTime)}", fontSize = 12.sp)
        SnapshotCard(segment.stage.snapshot)
        if (showSeparateReading) {
            TextButton({ expanded = !expanded }) { Text(if (expanded) "收起这段时间的分析" else "单独看这段时间的测算") }
            if (expanded) segment.stage.reports.forEach { EventReportCard(it) }
        }
    }
}

@Composable
private fun SnapshotCard(snapshot: DynamicEventSnapshot) {
    var expanded by rememberSaveable(snapshot) { mutableStateOf(false) }
    val traditionalWarnings = remember(snapshot.markers) {
        snapshot.markers.filter { it.startsWith("子水心理象") || it.startsWith("流年子水心理提醒") }
    }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GanzhiText(snapshot.pillars.joinToString("  ") { "${it.label}${it.pillar}" }, fontWeight = FontWeight.Bold)
            GanzhiText("日主${snapshot.dayMaster} · ${snapshot.strength.level.displayName} · ${snapshot.useGod.followPattern}")
            Text("当前用神：${snapshot.useGod.comprehensiveUseGod} · 喜神：${snapshot.useGod.comprehensiveJoyGod}")
            traditionalWarnings.forEach { warning ->
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.errorContainer) {
                    Text(warning, Modifier.fillMaxWidth().padding(9.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                }
            }
            TextButton({ expanded = !expanded }) { Text(if (expanded) "收起命盘依据" else "查看命盘依据") }
            if (expanded) {
                Text(if (snapshot.strength.deLing) "出生月份对日主有生扶。" else "出生月份对日主的生扶不足。", style = MaterialTheme.typography.bodyMedium)
                Text(if (snapshot.strength.deDi) "地支里的根气有支撑。" else "地支里的根气支撑不足。", style = MaterialTheme.typography.bodyMedium)
                Text(if (snapshot.strength.deZhu) "天干也有帮助日主的力量。" else "天干中帮助日主的力量偏少。", style = MaterialTheme.typography.bodyMedium)
                (listOf(snapshot.strength.rootText) + snapshot.markers.filterNot(traditionalWarnings::contains) + snapshot.relations.map { it.evidence })
                    .mapNotNull(EventNarrator::plainEvidence).distinct().forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

private val ExactTime = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private val ShortTime = DateTimeFormatter.ofPattern("MM-dd HH:mm")
