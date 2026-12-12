package com.example.huangli.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import com.example.huangli.ui.i18n.I18nText as Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.huangli.data.real.BirthProfileCalendar
import com.example.huangli.domain.model.*
import kotlin.math.abs

@Composable
fun BirthProfileScreen(
    profile: PersonalBirthProfile?,
    defaultGender: BaziGender,
    contentPadding: PaddingValues,
    onSave: (PersonalBirthProfile) -> Unit,
    onBack: () -> Unit,
) {
    var calendarName by rememberSaveable { mutableStateOf(profile?.enteredDate?.calendar?.name ?: BirthCalendarType.SOLAR.name) }
    var yearText by rememberSaveable { mutableStateOf(profile?.enteredDate?.year?.toString().orEmpty()) }
    var signedMonth by rememberSaveable { mutableIntStateOf(profile?.enteredDate?.let { if (it.isLeapMonth) -it.month else it.month } ?: 1) }
    var day by rememberSaveable { mutableIntStateOf(profile?.enteredDate?.day ?: 1) }
    var hourText by rememberSaveable { mutableStateOf(profile?.birthHour?.let { "%02d".format(it) }.orEmpty()) }
    var minuteText by rememberSaveable { mutableStateOf(profile?.birthMinute?.let { "%02d".format(it) }.orEmpty()) }
    var genderName by rememberSaveable { mutableStateOf((profile?.gender ?: defaultGender).name) }
    var marriageName by rememberSaveable { mutableStateOf((profile?.marriageStatus ?: MarriageStatus.UNKNOWN).name) }
    var marriageYearText by rememberSaveable { mutableStateOf(profile?.marriageYear?.toString().orEmpty()) }
    var picker by rememberSaveable { mutableStateOf<String?>(null) }
    var saveError by rememberSaveable { mutableStateOf<String?>(null) }
    val calendar = BirthCalendarType.valueOf(calendarName)
    val year = yearText.toIntOrNull()
    val input = year?.let { BirthDateInput(calendar, it, abs(signedMonth), day, signedMonth < 0) }
    val dateResult = remember(input) { runCatching { BirthProfileCalendar.toSolar(requireNotNull(input) { "请填写出生年份" }) } }
    val months = remember(calendar, year) { runCatching { BirthProfileCalendar.months(calendar, requireNotNull(year)) }.getOrDefault(emptyList()) }
    val dayCount = remember(calendar, year, signedMonth) { runCatching { BirthProfileCalendar.dayCount(calendar, requireNotNull(year), signedMonth) }.getOrDefault(0) }
    val draft = remember(input, hourText, minuteText, genderName, marriageName, marriageYearText) {
        runCatching {
            val status = MarriageStatus.valueOf(marriageName)
            val marriageYear = if (status == MarriageStatus.MARRIED) {
                requireNotNull(marriageYearText.toIntOrNull()) { "已婚请填写实际结婚年份" }
            } else null
            BirthProfileCalendar.create(
                requireNotNull(input) { "请填写出生年份" },
                requireNotNull(hourText.toIntOrNull()) { "请填写出生小时" },
                requireNotNull(minuteText.toIntOrNull()) { "请填写出生分钟" },
                BaziGender.valueOf(genderName),
            ).copy(marriageStatus = status, marriageYear = marriageYear)
        }
    }

    picker?.let { target ->
        val values = if (target == "month") months else (1..dayCount).toList()
        BirthChoiceDialog(
            title = if (target == "month") "选择${calendar.displayName}月份" else "选择${calendar.displayName}日期",
            values = values,
            selected = if (target == "month") signedMonth else day,
            label = { if (target == "month") BirthProfileCalendar.monthLabel(calendar, it) else BirthProfileCalendar.dayLabel(calendar, it) },
            onSelect = { if (target == "month") signedMonth = it else day = it; picker = null; saveError = null },
            onDismiss = { picker = null },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding().testTag("birth_profile_screen"),
        contentPadding = PaddingValues(18.dp, contentPadding.calculateTopPadding() + 10.dp, 18.dp, contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "返回我的") }
                Text("我的出生资料", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("出生日期", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BirthCalendarType.entries.forEach { option ->
                            FilterChip(calendar == option, {
                                if (calendar != option) {
                                    // 有效日期切换历法时保持同一天；空表单仅切换录入方式。
                                    dateResult.getOrNull()?.let { solar ->
                                        val converted = BirthProfileCalendar.fromSolar(solar, option)
                                        yearText = converted.year.toString()
                                        signedMonth = if (converted.isLeapMonth) -converted.month else converted.month
                                        day = converted.day
                                    } ?: run { signedMonth = abs(signedMonth) }
                                    calendarName = option.name
                                    saveError = null
                                }
                            }, label = { Text(option.displayName) }, modifier = Modifier.testTag("birth_calendar_${option.name}"))
                        }
                    }
                    OutlinedTextField(
                        value = yearText, onValueChange = { yearText = it.filter(Char::isDigit).take(4); saveError = null },
                        label = { Text("${calendar.displayName}出生年份") }, placeholder = { Text("例如 1990") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("birth_year"),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton({ picker = "month" }, enabled = months.isNotEmpty(), modifier = Modifier.weight(1f).testTag("birth_month")) {
                            Text(BirthProfileCalendar.monthLabel(calendar, signedMonth))
                        }
                        OutlinedButton({ picker = "day" }, enabled = dayCount > 0, modifier = Modifier.weight(1f).testTag("birth_day")) {
                            Text(BirthProfileCalendar.dayLabel(calendar, day))
                        }
                    }
                    if (calendar == BirthCalendarType.LUNAR) {
                        Text("月份中可选择当年的闰月。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (yearText.isNotEmpty() && dateResult.isFailure) {
                        Text(dateResult.exceptionOrNull()?.message.orEmpty(), color = MaterialTheme.colorScheme.error)
                    }
                    HorizontalDivider()
                    Text("出生时刻", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(hourText, { hourText = it.filter(Char::isDigit).take(2); saveError = null },
                            label = { Text("小时 0—23") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = hourText.isNotEmpty() && hourText.toIntOrNull() !in 0..23,
                            modifier = Modifier.weight(1f).testTag("birth_hour"))
                        OutlinedTextField(minuteText, { minuteText = it.filter(Char::isDigit).take(2); saveError = null },
                            label = { Text("分钟 0—59") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = minuteText.isNotEmpty() && minuteText.toIntOrNull() !in 0..59,
                            modifier = Modifier.weight(1f).testTag("birth_minute"))
                    }
                    Text("24 小时制 · 北京时间", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("性别", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BaziGender.entries.forEach { gender ->
                            FilterChip(genderName == gender.name, { genderName = gender.name }, label = { Text(gender.displayName) })
                        }
                    }
                    HorizontalDivider()
                    Text("婚姻资料", style = MaterialTheme.typography.titleMedium)
                    Text("用来区分“首次结婚应期”与“已婚后夫妻关系变化”。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarriageStatus.entries.forEach { status ->
                            FilterChip(
                                selected = marriageName == status.name,
                                onClick = {
                                    marriageName = status.name
                                    if (status != MarriageStatus.MARRIED) marriageYearText = ""
                                    saveError = null
                                },
                                label = { Text(status.displayName) },
                                modifier = Modifier.testTag("marriage_status_${status.name}"),
                            )
                        }
                    }
                    if (marriageName == MarriageStatus.MARRIED.name) {
                        OutlinedTextField(
                            value = marriageYearText,
                            onValueChange = { marriageYearText = it.filter(Char::isDigit).take(4); saveError = null },
                            label = { Text("实际结婚年份") },
                            placeholder = { Text("例如 2007") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("marriage_year"),
                        )
                    }
                }
            }
        }
        dateResult.getOrNull()?.let { solar ->
            item {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("日期核对", fontWeight = FontWeight.Bold)
                        Text(BirthProfileCalendar.format(BirthProfileCalendar.fromSolar(solar, BirthCalendarType.SOLAR)))
                        Text(BirthProfileCalendar.format(BirthProfileCalendar.fromSolar(solar, BirthCalendarType.LUNAR)))
                    }
                }
            }
        }
        item {
            Text("保存后用于我的排盘、择吉日和方向旺财；不会被临时查看的命盘覆盖。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            saveError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                draft.onSuccess { validated ->
                    runCatching { onSave(validated) }.onSuccess { onBack() }.onFailure { saveError = "保存失败，请重试" }
                }.onFailure { saveError = it.message }
            }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp).testTag("save_birth_profile")) { Text("保存出生资料") }
        }
    }
}

@Composable
private fun BirthChoiceDialog(title: String, values: List<Int>, selected: Int, label: (Int) -> String, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                items(values, key = { it }) { value ->
                    Row(Modifier.fillMaxWidth().clickable { onSelect(value) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(value == selected, onClick = null)
                        Text(label(value), Modifier.padding(start = 10.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("取消") } },
    )
}
