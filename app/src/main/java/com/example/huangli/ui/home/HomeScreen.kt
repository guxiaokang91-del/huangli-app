package com.example.huangli.ui.home

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.huangli.domain.model.AlmanacEncyclopedia
import com.example.huangli.domain.model.EncyclopediaEntry
import com.example.huangli.domain.model.YijiTermGlossary
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.LocalAppLanguage
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.ui.i18n.localizedLabel
import com.example.huangli.ui.i18n.localizedText
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huangli.domain.model.AlmanacDay
import com.example.huangli.domain.model.AppLanguage
import com.example.huangli.domain.model.HolidayBadgeKind
import com.example.huangli.domain.model.RegionalDayInfo
import com.example.huangli.domain.model.RegionalHolidayEngine
import com.example.huangli.domain.model.AlmanacHour
import com.example.huangli.domain.model.AlmanacMetadata
import com.example.huangli.domain.model.Ganzhi
import com.example.huangli.domain.model.HourLuck
import com.example.huangli.domain.model.AuspiciousSpiritMatch
import com.example.huangli.domain.model.DailyAlmanacDetails
import com.example.huangli.domain.model.HourAuspiciousSpirits
import com.example.huangli.domain.model.HourShenshaMetadata
import com.example.huangli.domain.model.HourShenshaResult
import com.example.huangli.domain.model.LunarDate
import com.example.huangli.domain.model.RuleEvidence
import com.example.huangli.domain.model.ReligiousFestival
import com.example.huangli.domain.model.YijiDecision
import com.example.huangli.domain.model.YijiResult
import com.example.huangli.domain.model.YijiRuleMetadata
import com.example.huangli.domain.model.YijiVerdict
import com.example.huangli.domain.model.SavedBazi
import com.example.huangli.domain.model.CalendarNote
import com.example.huangli.ui.calendar.CalendarNoteEditorDialog
import com.example.huangli.ui.calendar.CalendarNotesCard
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.DayMasterStrength
import com.example.huangli.domain.model.DirectionWealthAdvice
import com.example.huangli.domain.calculator.BaziCalculator
import com.example.huangli.data.real.DirectionWealthRule
import com.example.huangli.data.real.FestivalHomeStyleRule
import com.example.huangli.data.real.HomeFestivalMood
import com.example.huangli.data.real.HomeFestivalStyle
import com.example.huangli.data.real.FourStrikeMatch
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.data.remote.RemoteAnnouncement
import com.example.huangli.ui.HuangliUiState
import com.example.huangli.ui.remote.InlineAnnouncementCard
import com.example.huangli.ui.common.GanzhiText
import com.example.huangli.ui.theme.HuangliTheme
import androidx.core.view.WindowCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    uiState: HuangliUiState,
    contentPadding: PaddingValues,
    displayName: String,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    personalBazi: SavedBazi? = null,
    baziCalculator: BaziCalculator? = null,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageChange: ((AppLanguage) -> Unit)? = null,
    announcement: RemoteAnnouncement? = null,
    onDismissAnnouncement: () -> Unit = {},
    notes: List<CalendarNote> = emptyList(),
    onOpenNotesForSelectedDay: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showLoadingIndicator by remember { mutableStateOf(false) }
    val activeLang = LocalAppLanguage.current
    val regionalInfo = remember(uiState.selectedDate, activeLang) {
        RegionalHolidayEngine.resolve(uiState.selectedDate, activeLang)
    }
    val festivalStyle = remember(uiState.selectedDay, regionalInfo) {
        uiState.selectedDay?.let {
            FestivalHomeStyleRule.resolve(
                festivals = it.festivals,
                solarTerm = it.solarTerm,
                regionalMemorial = regionalInfo.memorialName,
                regionalHoliday = regionalInfo.holidayName,
            )
        } ?: HomeFestivalStyle(HomeFestivalMood.NORMAL)
    }
    val baseColors = MaterialTheme.colorScheme
    val homeColors = when (festivalStyle.mood) {
        HomeFestivalMood.CELEBRATION -> baseColors.copy(
            background = Color(0xFFA50F15),
            onBackground = Color(0xFFFFF4D6),
            surface = Color(0xFFB91F24),
            onSurface = Color(0xFFFFF7E5),
            surfaceVariant = Color(0xFF891015),
            onSurfaceVariant = Color(0xFFFFDFA0),
            primary = Color(0xFFFFD36A),
            onPrimary = Color(0xFF5B080B),
            primaryContainer = Color(0xFF7B0B10),
            onPrimaryContainer = Color(0xFFFFE6AA),
            secondary = Color(0xFFBFF3D0),
            onSecondary = Color(0xFF123D27),
            secondaryContainer = Color(0xFFD23539),
            onSecondaryContainer = Color.White,
            tertiary = Color(0xFFFFD36A),
            tertiaryContainer = Color(0xFFFFDFA0),
            onTertiaryContainer = Color(0xFF4D2300),
            errorContainer = Color(0xFF4E080B),
            onErrorContainer = Color(0xFFFFDAD6),
            outline = Color(0xFFE0A44B),
        )
        HomeFestivalMood.MEMORIAL -> baseColors.copy(
            background = Color(0xFFF0F0F0),
            onBackground = Color(0xFF292A2C),
            surface = Color.White,
            onSurface = Color(0xFF292A2C),
            surfaceVariant = Color(0xFFE1E2E3),
            onSurfaceVariant = Color(0xFF55585D),
            primary = Color(0xFF5D6065),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD9DADC),
            onPrimaryContainer = Color(0xFF292A2C),
            secondaryContainer = Color(0xFFE4E5E6),
            onSecondaryContainer = Color(0xFF383A3D),
            tertiaryContainer = Color(0xFFDADBDD),
            onTertiaryContainer = Color(0xFF343639),
            outline = Color(0xFF8C8F94),
        )
        HomeFestivalMood.NORMAL -> baseColors
    }
    val pageBrush = when (festivalStyle.mood) {
        HomeFestivalMood.CELEBRATION -> Brush.verticalGradient(
            colors = listOf(Color(0xFFC41B22), Color(0xFF9E1118), Color(0xFF6E0A10)),
        )
        HomeFestivalMood.MEMORIAL -> Brush.verticalGradient(
            listOf(Color.White, Color(0xFFF0F0F0), Color(0xFFE2E3E4)),
        )
        HomeFestivalMood.NORMAL -> Brush.verticalGradient(
            listOf(baseColors.background, baseColors.background),
        )
    }
    val view = LocalView.current
    val activity = view.context.findActivity()
    val systemDark = isSystemInDarkTheme()
    val useDarkStatusBarIcons = when (festivalStyle.mood) {
        HomeFestivalMood.CELEBRATION -> false
        else -> !systemDark
    }
    SideEffect {
        activity?.setLightStatusBarIcons(useDarkStatusBarIcons)
    }
    LaunchedEffect(activity, useDarkStatusBarIcons) {
        // Some OEM skins re-apply their default icon mode after a navigation
        // transition. Reassert the requested contrast after the transition frames.
        delay(80)
        activity?.setLightStatusBarIcons(useDarkStatusBarIcons)
        delay(240)
        activity?.setLightStatusBarIcons(useDarkStatusBarIcons)
    }
    DisposableEffect(activity, systemDark) {
        onDispose {
            activity?.setLightStatusBarIcons(!systemDark)
        }
    }
    val selectedFourStrike = remember(personalBazi, uiState.selectedDay) {
        val day = uiState.selectedDay
        if (personalBazi == null || day == null) null else runCatching {
            TraditionalPersonalRuleEngine.fourStrike(
                natalYearBranch = TraditionalPersonalRuleEngine.birthYearBranch(personalBazi),
                currentYearBranch = day.ganzhi.year.takeLast(1),
                currentDayBranch = day.ganzhi.day.takeLast(1),
            )
        }.getOrNull()
    }
    val directionWealthProfile by produceState<DirectionWealthProfile?>(
        initialValue = null,
        key1 = personalBazi,
        key2 = baziCalculator,
    ) {
        value = if (personalBazi == null || baziCalculator == null) {
            null
        } else {
            withContext(Dispatchers.Default) {
                runCatching {
                    val chart = baziCalculator.calculate(
                        BaziRequest(
                            birthDate = LocalDate.parse(personalBazi.birthDate),
                            birthHour = personalBazi.birthHour,
                            birthMinute = personalBazi.birthMinute,
                            gender = personalBazi.gender,
                        ),
                    )
                    DirectionWealthProfile(
                        dayMaster = chart.dayMaster,
                        strength = chart.dayMasterProfile.strength.level,
                    )
                }.getOrNull()
            }
        }
    }
    val selectedDirectionWealth = remember(directionWealthProfile, uiState.selectedDay) {
        val profile = directionWealthProfile
        val dayPillar = uiState.selectedDay?.ganzhi?.day
        if (profile == null || dayPillar.isNullOrBlank()) null else {
            DirectionWealthRule.evaluate(
                dayMaster = profile.dayMaster,
                strength = profile.strength,
                dayPillar = dayPillar,
            ).takeIf(DirectionWealthAdvice::isRecommendedDay)
        }
    }

    LaunchedEffect(uiState.selectedDate, uiState.isLoading, uiState.selectedDay) {
        showLoadingIndicator = false
        if (uiState.isLoading && uiState.selectedDay == null) {
            // 本地计算很快时不闪一下进度条；确实超过这个时间才给出反馈。
            delay(180)
            showLoadingIndicator = true
        }
    }

    if (showDatePicker) {
        HuangliDatePicker(
            initialDate = uiState.selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                showDatePicker = false
                onSelectDate(date)
            },
        )
    }

    MaterialTheme(colorScheme = homeColors) {
        CompositionLocalProvider(LocalContentColor provides homeColors.onBackground) {
        Box(modifier = modifier.fillMaxSize().background(pageBrush)) {
            if (festivalStyle.mood == HomeFestivalMood.CELEBRATION) {
                FestiveBackgroundPattern(Modifier.matchParentSize())
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 18.dp,
                    top = contentPadding.calculateTopPadding() + 14.dp,
                    end = 18.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
        item {
            HomeHeader(
                date = uiState.selectedDate,
                displayName = displayName,
                showLanternBlessings = festivalStyle.mood == HomeFestivalMood.CELEBRATION,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onToday = onToday,
                onOpenDatePicker = { showDatePicker = true },
                currentLanguage = currentLanguage,
                onLanguageChange = onLanguageChange,
            )
        }
        item {
            WeekStrip(
                selectedDate = uiState.selectedDate,
                onSelectDate = onSelectDate,
            )
        }
        if (announcement != null) {
            item(key = "inline_announcement_${announcement.id}") {
                InlineAnnouncementCard(
                    announcement = announcement,
                    onDismiss = onDismissAnnouncement,
                )
            }
        }

        if (showLoadingIndicator && uiState.isLoading && uiState.selectedDay == null) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        uiState.errorMessage?.let { message ->
            item { ErrorCard(message = message, onRetry = onToday) }
        }

        uiState.selectedDay?.let { day ->
            item {
                DateHeroCard(day = day, festivalStyle = festivalStyle)
            }
            if (regionalInfo.statusSummary != null || regionalInfo.memorialName != null) {
                item(key = "home_regional_holiday_${uiState.selectedDate}_${activeLang}") {
                    RegionalHolidayBanner(info = regionalInfo)
                }
            }
            if (onOpenNotesForSelectedDay != null) {
                val pendingCount = notes.count { it.date == uiState.selectedDate && !it.isCompleted }
                if (pendingCount > 0) {
                    item(key = "home_day_notes_hint_${uiState.selectedDate}") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenNotesForSelectedDay),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "📌 当日有 ${pendingCount} 条待办记事",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "前往记事 ›",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
            selectedFourStrike?.let { match -> item { FourStrikeWarningCard(match) } }
            selectedDirectionWealth?.let { advice -> item { DirectionWealthCard(advice) } }
            item {
                YiJiSection(yiji = day.yiji)
            }
            item { AlmanacDetailsCard(day = day) }
            item { HourlyLuckSection(hours = day.hours) }
            item { HourShenshaSection(result = day.hourShensha) }
        }
        }
        }
        }
    }
}

@Composable
private fun RegionalHolidayBanner(info: RegionalDayInfo) {
    val accent = when (info.badgeKind) {
        HolidayBadgeKind.STATUTORY_REST -> Color(0xFF1F9D63)
        HolidayBadgeKind.MAKEUP_WORKDAY -> Color(0xFFD97706)
        HolidayBadgeKind.MEMORIAL -> Color(0xFF55585D)
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            info.badgeText?.let { tag ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent,
                ) {
                    Text(
                        text = tag,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                info.statusSummary?.let { summary ->
                    Text(
                        text = summary,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (info.memorialName != null && info.badgeKind != HolidayBadgeKind.MEMORIAL) {
                    Text(
                        text = "哀悼纪念 · ${info.memorialName}",
                        color = Color(0xFF55585D),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                if (info.regionLabel.isNotBlank()) {
                    Text(
                        text = info.regionLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun Activity.setLightStatusBarIcons(light: Boolean) {
    (this as? ComponentActivity)?.enableEdgeToEdge(
        statusBarStyle = if (light) {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        },
        navigationBarStyle = SystemBarStyle.auto(
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.TRANSPARENT,
        ),
    )
    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = light
}

@Composable
private fun FestiveBackgroundPattern(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "festive_fireworks")
    val clock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "firework_clock",
    )

    Canvas(modifier) {
        val warmGold = Color(0xFFFFDF8E)
        val champagne = Color(0xFFFFF6D6)
        val coralGold = Color(0xFFFFA86B)
        val roseGold = Color(0xFFFF8878)

        // 1. Soft imperial radial glow at top-center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(warmGold.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(size.width * 0.50f, size.height * 0.08f),
                radius = size.width * 0.78f,
            ),
            radius = size.width * 0.78f,
            center = Offset(size.width * 0.50f, size.height * 0.08f),
        )

        // 2. Subtle silk cloud filigree arcs at corners
        fun drawSilkArcs(center: Offset, baseRadius: Float, count: Int, alpha: Float) {
            for (i in 0 until count) {
                val r = baseRadius + i * 24.dp.toPx()
                drawCircle(
                    color = warmGold.copy(alpha = alpha * (1f - i * 0.18f)),
                    radius = r,
                    center = center,
                    style = Stroke(width = 0.85.dp.toPx()),
                )
            }
        }
        drawSilkArcs(Offset(-size.width * 0.06f, 48.dp.toPx()), 62.dp.toPx(), 4, 0.11f)
        drawSilkArcs(Offset(size.width * 1.06f, 92.dp.toPx()), 58.dp.toPx(), 4, 0.10f)

        // 3. Dynamic multi-stage animated parabolic fireworks (launch -> burst -> gravity droop & twinkle)
        fun drawAnimatedFirework(
            cxFraction: Float,
            cyPx: Float,
            maxRadiusPx: Float,
            phaseOffset: Float,
            rayCount: Int,
            tint: Color,
        ) {
            val t = (clock + phaseOffset) % 1f
            val cx = size.width * cxFraction

            if (t < 0.16f) {
                // Stage 1: graceful rising comet trail
                val rise = t / 0.16f
                val easedRise = 1f - (1f - rise) * (1f - rise)
                val startY = cyPx + maxRadiusPx * 1.35f
                val headY = startY + (cyPx - startY) * easedRise
                val tailY = (headY + maxRadiusPx * 0.42f).coerceAtMost(startY)
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(champagne.copy(alpha = 0.75f * rise), Color.Transparent),
                        startY = headY,
                        endY = tailY,
                    ),
                    start = Offset(cx, headY),
                    end = Offset(cx, tailY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = champagne.copy(alpha = 0.85f * rise),
                    radius = 2.4.dp.toPx(),
                    center = Offset(cx, headY),
                )
                return
            }

            // Stage 2 & 3: parabolic bloom + soft glowing center + twinkling fade-out
            val bt = (t - 0.16f) / 0.84f // 0..1
            val expand = 1f - (1f - bt) * (1f - bt) * (1f - bt) // cubic ease-out
            val alpha = when {
                bt < 0.15f -> bt / 0.15f
                bt < 0.62f -> 1f
                else -> ((1f - bt) / 0.38f).coerceIn(0f, 1f)
            } * 0.56f

            if (alpha <= 0.01f) return

            // Warm blooming flash halo at center
            if (bt < 0.35f) {
                val haloAlpha = (1f - bt / 0.35f) * 0.34f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(champagne.copy(alpha = haloAlpha), Color.Transparent),
                        center = Offset(cx, cyPx),
                        radius = maxRadiusPx * 0.65f,
                    ),
                    radius = maxRadiusPx * 0.65f,
                    center = Offset(cx, cyPx),
                )
            }

            val gravityDrop = maxRadiusPx * 0.34f * bt * bt
            val trailSpan = 0.24f * (1f - bt * 0.55f)

            for (i in 0 until rayCount) {
                val angle = (i.toDouble() / rayCount) * Math.PI * 2.0
                val isOuter = i % 2 == 0
                val lenScale = if (isOuter) 1f else 0.66f
                val headDist = maxRadiusPx * lenScale * expand
                val tailDist = (maxRadiusPx * lenScale * (expand - trailSpan)).coerceAtLeast(0f)

                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()

                val headX = cx + cosA * headDist
                val headY = cyPx + sinA * headDist + gravityDrop * lenScale
                val tailX = cx + cosA * tailDist
                val tailY = cyPx + sinA * tailDist + gravityDrop * lenScale * 0.55f

                // Subtle twinkle per spark near end of life
                val twinkle = if (bt > 0.55f) {
                    0.65f + 0.35f * sin((bt * 26f + i * 1.7f).toDouble()).toFloat()
                } else {
                    1f
                }
                val sparkColor = if (isOuter) tint else champagne
                val sparkAlpha = (alpha * twinkle).coerceIn(0f, 0.72f)

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, sparkColor.copy(alpha = sparkAlpha)),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY),
                    ),
                    start = Offset(tailX, tailY),
                    end = Offset(headX, headY),
                    strokeWidth = if (isOuter) 1.55.dp.toPx() else 1.15.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                // Glowing spark tip
                drawCircle(
                    color = champagne.copy(alpha = (sparkAlpha * 1.25f).coerceAtMost(0.85f)),
                    radius = if (isOuter) 1.9.dp.toPx() else 1.3.dp.toPx(),
                    center = Offset(headX, headY),
                )
            }
        }

        // 5 staggered fireworks across upper & mid background
        drawAnimatedFirework(0.50f, 76.dp.toPx(), 54.dp.toPx(), phaseOffset = 0.00f, rayCount = 22, tint = warmGold)
        drawAnimatedFirework(0.18f, 235.dp.toPx(), 46.dp.toPx(), phaseOffset = 0.22f, rayCount = 18, tint = coralGold)
        drawAnimatedFirework(0.84f, 340.dp.toPx(), 56.dp.toPx(), phaseOffset = 0.46f, rayCount = 20, tint = warmGold)
        drawAnimatedFirework(0.24f, 560.dp.toPx(), 44.dp.toPx(), phaseOffset = 0.68f, rayCount = 16, tint = roseGold)
        drawAnimatedFirework(0.76f, 740.dp.toPx(), 50.dp.toPx(), phaseOffset = 0.84f, rayCount = 18, tint = warmGold)
    }
}

private data class DirectionWealthProfile(
    val dayMaster: String,
    val strength: DayMasterStrength,
)

@Composable
private fun FourStrikeWarningCard(match: FourStrikeMatch) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(match.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            Text(match.message, color = MaterialTheme.colorScheme.onErrorContainer)
            Text("依据：${match.evidence}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
            Text("这是传统神煞提示，不等于现实中必然发生灾祸。", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.78f))
        }
    }
}

@Composable
private fun DirectionWealthCard(advice: DirectionWealthAdvice) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                advice.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(advice.message, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(
                "取用：${advice.matchedRole} · 目标五行${advice.targetElements.joinToString("、") { it.displayName }}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.82f),
            )
            Text(
                "传统民俗参考；实际出行请结合距离、交通和安全情况。",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun HomeHeader(
    date: LocalDate,
    displayName: String,
    showLanternBlessings: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onOpenDatePicker: () -> Unit,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageChange: ((AppLanguage) -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "每日黄历",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = if (displayName.isBlank()) "从容看今日，安心作安排" else "$displayName，今天也从容安排",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (onLanguageChange != null) {
                var langMenuExpanded by remember { mutableStateOf(false) }
                val activeResolved = LocalAppLanguage.current
                val badgeLabel = when (activeResolved) {
                    ResolvedLanguage.ZH_HANS -> "简 / 繁 / EN"
                    ResolvedLanguage.ZH_HANT -> "繁 / 简 / EN"
                    ResolvedLanguage.EN -> "EN / 繁 / 简"
                }
                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { langMenuExpanded = true },
                    ) {
                        Text(
                            text = badgeLabel,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false },
                    ) {
                        AppLanguage.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.localizedLabel(activeResolved),
                                        fontWeight = if (option == currentLanguage) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onLanguageChange(option)
                                },
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "本地历法",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (showLanternBlessings) {
                FestivalLanternBlessing(
                    blessing = "吉祥",
                )
            } else {
                IconButton(onClick = onPreviousDay) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "前一天")
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenDatePicker)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.SIMPLIFIED_CHINESE)),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (showLanternBlessings) {
                FestivalLanternBlessing(
                    blessing = "如意",
                )
            } else {
                IconButton(onClick = onNextDay) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "后一天")
                }
            }
        }

        if (showLanternBlessings) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPreviousDay) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "前一天")
                }
                OutlinedButton(onClick = onToday) {
                    Text("回到今天")
                }
                IconButton(onClick = onNextDay) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "后一天")
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                OutlinedButton(onClick = onToday) {
                    Text("回到今天")
                }
            }
        }
    }
}

@Composable
private fun FestivalLanternBlessing(
    blessing: String,
) {
    val gold = Color(0xFFFFDF8E)
    val deepGold = Color(0xFFD99A2E)
    val swayTransition = rememberInfiniteTransition(label = "lantern_sway_$blessing")
    val isRight = blessing.startsWith("如")
    val swayDeg by swayTransition.animateFloat(
        initialValue = if (isRight) 3.0f else -3.0f,
        targetValue = if (isRight) -3.0f else 3.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRight) 2900 else 2600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sway_deg",
    )
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(94.dp)
            .graphicsLayer {
                rotationZ = swayDeg
                transformOrigin = TransformOrigin(0.5f, 0f)
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val centerX = size.width / 2f
            val bodyLeft = 6.dp.toPx()
            val bodyTop = 14.dp.toPx()
            val bodyWidth = size.width - 12.dp.toPx()
            val bodyHeight = 54.dp.toPx()
            val baseY = bodyTop + bodyHeight

            // Warm outer lantern halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFCF6B), Color.Transparent),
                    center = Offset(centerX, bodyTop + bodyHeight * 0.5f),
                    radius = bodyWidth * 0.85f,
                ),
                radius = bodyWidth * 0.85f,
                center = Offset(centerX, bodyTop + bodyHeight * 0.5f),
            )

            // Hanging gold cord & ring
            drawLine(gold, Offset(centerX, 0f), Offset(centerX, bodyTop - 3.dp.toPx()), strokeWidth = 1.6.dp.toPx())
            drawCircle(gold, radius = 2.6.dp.toPx(), center = Offset(centerX, 4.dp.toPx()), style = Stroke(1.3.dp.toPx()))

            // Lantern body (rich luminous palace red)
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF2553F), Color(0xFFD11B24), Color(0xFF9B0E17)),
                    center = Offset(centerX, bodyTop + bodyHeight * 0.45f),
                    radius = bodyWidth * 0.72f,
                ),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(22.dp.toPx()),
            )
            // Subtle curved ribs (bamboo frame)
            drawOval(
                color = gold.copy(alpha = 0.25f),
                topLeft = Offset(bodyLeft + bodyWidth * 0.20f, bodyTop + 1.dp.toPx()),
                size = Size(bodyWidth * 0.60f, bodyHeight - 2.dp.toPx()),
                style = Stroke(0.9.dp.toPx()),
            )
            // Outer fine gold rim
            drawRoundRect(
                color = gold.copy(alpha = 0.88f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(22.dp.toPx()),
                style = Stroke(1.3.dp.toPx()),
            )

            // Gold top & bottom palace caps
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(deepGold, gold, deepGold)),
                topLeft = Offset(bodyLeft + 11.dp.toPx(), bodyTop - 3.5.dp.toPx()),
                size = Size(bodyWidth - 22.dp.toPx(), 5.5.dp.toPx()),
                cornerRadius = CornerRadius(2.5.dp.toPx()),
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(deepGold, gold, deepGold)),
                topLeft = Offset(bodyLeft + 11.dp.toPx(), baseY - 1.5.dp.toPx()),
                size = Size(bodyWidth - 22.dp.toPx(), 5.5.dp.toPx()),
                cornerRadius = CornerRadius(2.5.dp.toPx()),
            )

            // Refined Chinese knot bead + graceful 5-strand silk tassel
            val knotY = baseY + 8.dp.toPx()
            drawLine(gold, Offset(centerX, baseY + 3.dp.toPx()), Offset(centerX, knotY), strokeWidth = 1.6.dp.toPx())
            drawCircle(color = gold, radius = 3.dp.toPx(), center = Offset(centerX, knotY))
            val tasselOffsets = listOf(-4.5f, -2.2f, 0f, 2.2f, 4.5f)
            tasselOffsets.forEachIndexed { idx, dxDp ->
                val endY = size.height - if (idx == 0 || idx == 4) 2.5.dp.toPx() else 0.5.dp.toPx()
                drawLine(
                    color = gold.copy(alpha = if (idx == 2) 0.95f else 0.72f),
                    start = Offset(centerX + (dxDp * 0.35f).dp.toPx(), knotY + 2.5.dp.toPx()),
                    end = Offset(centerX + dxDp.dp.toPx(), endY),
                    strokeWidth = 1.05.dp.toPx(),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = blessing.toCharArray().joinToString("\n"),
                color = Color(0xFFFFF3CC),
                fontFamily = FontFamily.Serif,
                fontSize = 13.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WeekStrip(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
) {
    val dates = (-3L..3L).map(selectedDate::plusDays)
    val today = LocalDate.now(CHINA_ZONE)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        dates.forEach { date ->
            val selected = date == selectedDate
            val background = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Transparent
            }
            val contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(background)
                    .clickable { onSelectDate(date) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = weekLabel(date),
                    color = contentColor.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                date == today && selected -> MaterialTheme.colorScheme.onPrimary
                                date == today -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun DateHeroCard(day: AlmanacDay, festivalStyle: HomeFestivalStyle = HomeFestivalStyle(HomeFestivalMood.NORMAL)) {
    var selectedFestival by remember { mutableStateOf<Pair<String, ReligiousFestival>?>(null) }
    var selectedHeroEntry by remember { mutableStateOf<EncyclopediaEntry?>(null) }
    selectedHeroEntry?.let { entry ->
        EncyclopediaEntryDialog(rawEntry = entry, onDismiss = { selectedHeroEntry = null })
    }
    val shape = RoundedCornerShape(28.dp)
    val primary = when (festivalStyle.mood) {
        HomeFestivalMood.CELEBRATION -> Color(0xFFB51E23)
        HomeFestivalMood.MEMORIAL -> Color(0xFF6A6D72)
        HomeFestivalMood.NORMAL -> MaterialTheme.colorScheme.primary
    }
    val primaryDark = when (festivalStyle.mood) {
        HomeFestivalMood.CELEBRATION -> Color(0xFF751014)
        HomeFestivalMood.MEMORIAL -> Color(0xFF3D3F43)
        HomeFestivalMood.NORMAL -> MaterialTheme.colorScheme.primary.copy(red = primary.red * 0.72f)
    }

    selectedFestival?.let { (tradition, festival) ->
        ReligiousFestivalDialog(
            tradition = tradition,
            festival = festival,
            onDismiss = { selectedFestival = null },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(primary, primaryDark)))
            .then(
                if (festivalStyle.mood == HomeFestivalMood.CELEBRATION) {
                    Modifier.border(2.dp, Color(0xFFFFD36A), shape)
                } else Modifier
            )
            .padding(24.dp),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.minDimension * 0.54f,
                center = Offset(size.width, 0f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.minDimension * 0.32f,
                center = Offset(0f, size.height),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = day.date.format(DateTimeFormatter.ofPattern("yyyy-MM")),
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = day.lunarDate.localizedText(LocalAppLanguage.current),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.End,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = day.date.dayOfMonth.toString(),
                    modifier = Modifier.padding(end = 10.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    softWrap = false,
                    maxLines = 1,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    day.solarTerm?.let { term ->
                        Text(
                            text = term,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedHeroEntry = AlmanacEncyclopedia.explainField("节气", term, day) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.End,
                        )
                    }
                    ReligiousFestivalLine("道教", day.taoFestivals) { selectedFestival = "道教" to it }
                    ReligiousFestivalLine("佛教", day.buddhistFestivals) { selectedFestival = "佛教" to it }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = weekLabel(day.date, longName = true),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = day.festivals.joinToString(" · "),
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.End,
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GanzhiItem("年柱", day.ganzhi.year, Modifier.weight(1f)) {
                    selectedHeroEntry = AlmanacEncyclopedia.explainField("年柱", "${day.ganzhi.year}年（生肖${day.zodiac}）", day)
                }
                GanzhiItem("月柱", day.ganzhi.month, Modifier.weight(1f)) {
                    selectedHeroEntry = AlmanacEncyclopedia.explainField("月柱", "${day.ganzhi.month}月", day)
                }
                GanzhiItem("日柱", day.ganzhi.day, Modifier.weight(1f)) {
                    selectedHeroEntry = AlmanacEncyclopedia.explainField("日柱", "${day.ganzhi.day}日", day)
                }
            }

        }
    }
}

@Composable
private fun ReligiousFestivalLine(
    label: String,
    festivals: List<ReligiousFestival>,
    onFestivalClick: (ReligiousFestival) -> Unit,
) {
    if (festivals.isEmpty()) return
    festivals.sortedByDescending { label == "道教" && it.name == "天赦日" }.forEach { festival ->
        val highlighted = label == "道教" && festival.name == "天赦日"
        Surface(
            modifier = Modifier.clickable { onFestivalClick(festival) },
            shape = RoundedCornerShape(50),
            color = if (highlighted) Color(0xFFFFDC86) else Color.White.copy(alpha = 0.14f),
            border = if (highlighted) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFF0BE)) else null,
        ) {
            Text(
                text = if (highlighted) "✦ 道教 · 天赦日" else "$label · ${festival.name}",
                modifier = Modifier.padding(horizontal = if (highlighted) 12.dp else 9.dp, vertical = if (highlighted) 7.dp else 4.dp),
                color = if (highlighted) Color(0xFF533508) else Color.White,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal,
                fontSize = if (highlighted) 15.sp else 12.sp,
                lineHeight = if (highlighted) 20.sp else 16.sp,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun ReligiousFestivalDialog(
    tradition: String,
    festival: ReligiousFestival,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        icon = {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Text(tradition.take(1), color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.Bold)
                }
            }
        },
        title = { Text("$tradition · ${festival.name}") },
        text = {
            val isEnDlg = LocalAppLanguage.current == ResolvedLanguage.EN
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEnDlg) "Traditional ${if (tradition == "道教") "Taoist" else "Buddhist"} calendar observance recorded in classical liturgical almanacs for mindfulness and cultural heritage reference." else festival.description,
                    style = MaterialTheme.typography.bodyLarge,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                Text("日期依据", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isEnDlg) "Matched by traditional lunar date & sexagenary (Ganzhi) calendar rules." else festival.dateBasis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@Composable
private fun GanzhiItem(label: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Surface(
        modifier = if (onClick != null) modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick) else modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.9f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = label, color = Color(0xFF6F5D57), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            GanzhiText(
                text = value,
                color = Color(0xFF2F2825),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge,
                preserveGanzhiInEnglish = true,
            )
        }
    }
}

@Composable
private fun YiJiSection(yiji: YijiResult) {
    var selectedDecision by remember { mutableStateOf<YijiDecision?>(null) }

    selectedDecision?.let { decision ->
        YijiMeaningDialog(
            decision = decision,
            onDismiss = { selectedDecision = null },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(title = "今日宜忌", subtitle = "点击词条查看解释")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ActivityCard(
                title = "宜",
                description = "顺势而为",
                decisions = yiji.decisions.filter { it.verdict == YijiVerdict.SUITABLE },
                accent = MaterialTheme.colorScheme.secondary,
                onDecisionClick = { selectedDecision = it },
                modifier = Modifier.weight(1f),
            )
            ActivityCard(
                title = "忌",
                description = "暂缓为佳",
                decisions = yiji.decisions.filter { it.verdict == YijiVerdict.AVOID },
                accent = MaterialTheme.colorScheme.primary,
                onDecisionClick = { selectedDecision = it },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ActivityCard(
    title: String,
    description: String,
    decisions: List<YijiDecision>,
    accent: Color,
    onDecisionClick: (YijiDecision) -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier.defaultMinSize(minHeight = 212.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val isEnBadge = LocalAppLanguage.current == ResolvedLanguage.EN
                Surface(shape = CircleShape, color = accent) {
                    Box(
                        modifier = if (isEnBadge) Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 32.dp).padding(horizontal = 10.dp) else Modifier.size(36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isEnBadge) 13.sp else 18.sp,
                        )
                    }
                }
                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (decisions.isEmpty()) {
                Text(
                    text = "无",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            decisions.forEach { decision ->
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = accent.copy(alpha = 0.1f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDecisionClick(decision) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = decision.displayName,
                            modifier = Modifier.weight(1f),
                            color = accent,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "查看${decision.displayName}解释",
                            modifier = Modifier.size(14.dp),
                            tint = accent.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YijiMeaningDialog(
    decision: YijiDecision,
    onDismiss: () -> Unit,
) {
    val verdictText = if (decision.verdict == YijiVerdict.SUITABLE) "宜" else "忌"
    val verdictColor = if (decision.verdict == YijiVerdict.SUITABLE) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        icon = {
            val isEnVerdict = LocalAppLanguage.current == ResolvedLanguage.EN
            Surface(shape = CircleShape, color = verdictColor) {
                Box(
                    modifier = if (isEnVerdict) Modifier.defaultMinSize(minWidth = 40.dp, minHeight = 36.dp).padding(horizontal = 12.dp) else Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = verdictText,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isEnVerdict) 14.sp else 18.sp,
                    )
                }
            }
        },
        title = { Text("“${decision.displayName}”是什么意思") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = AppLocalization.localizeYijiMeaning(decision.displayName, decision.meaning, LocalAppLanguage.current),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                Text(
                    text = "今日判定：$verdictText",
                    color = verdictColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "规则依据：${decision.evidence.explanation}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("知道了") }
        },
    )
}

@Composable
private fun AlmanacDetailsCard(
    day: AlmanacDay,
) {
    var selectedEntry by remember { mutableStateOf<EncyclopediaEntry?>(null) }
    selectedEntry?.let { entry ->
        EncyclopediaEntryDialog(rawEntry = entry, onDismiss = { selectedEntry = null })
    }
    val openField: (String, String) -> Unit = { label, value ->
        selectedEntry = AlmanacEncyclopedia.explainField(label, value, day)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(title = "当日信息", subtitle = "点击任意词条查看详解")
        DailyInfoGroupCard(title = "历法信息", subtitle = "点击词条看释义") {
            CompactDetailPair("道历日期", day.details.taoDateText, "佛历日期", day.details.buddhistDateText, openField)
            CompactDetailPair("生肖", day.zodiac, "星座", day.details.constellation, openField)
            CompactDetailPair("星宿", day.details.starMansion, "十二值星", day.details.twelveDuty, openField)
            CompactDetailPair("六曜", day.details.liuYao, "九星", day.details.nineStar, openField)
            CompactDetailPair("日禄", day.details.dayLu, "月相", day.details.moonPhase, openField)
            CompactDetailPair("儒略日", day.details.julianDay, "三元九运", day.details.threeYuanNineYun, openField)
            DetailRow("干支", "${day.ganzhi.year}年 · ${day.ganzhi.month}月 · ${day.ganzhi.day}日", colorGanzhi = true, onClick = openField)
        }
        DailyInfoGroupCard(title = "神煞与方位", subtitle = "点击神煞与方位看详解") {
            CompactDetailPair("今日胎神", day.details.dayFetalGod, "本月胎神", day.details.monthFetalGod, openField)
            CompactDetailPair("冲煞", "${day.clash} · ${day.shaDirection}", "十二天神", day.details.twelveDeity, openField)
            InteractiveGodsRow(
                label = "吉神宜趋",
                gods = day.details.auspiciousGods,
                isAuspicious = true,
                onGodClick = { selectedEntry = AlmanacEncyclopedia.explainDailyGod(it, isAuspicious = true) },
            )
            InteractiveGodsRow(
                label = "凶神宜忌",
                gods = day.details.inauspiciousGods,
                isAuspicious = false,
                onGodClick = { selectedEntry = AlmanacEncyclopedia.explainDailyGod(it, isAuspicious = false) },
            )
            DetailRow("吉神方位", day.luckyDirections.joinToString(" · "), onClick = openField)
            DetailRow("彭祖百忌", day.pengZu.joinToString("；"), onClick = openField)
        }
        DailyInfoGroupCard(title = "节气与物候", subtitle = "点击节令与歌诀看详解") {
            CompactDetailPair("三伏数九", day.details.seasonalPeriod, "物候", day.details.phenology, openField)
            DetailRow("上一节气", day.details.previousSolarTerm, onClick = openField)
            DetailRow("下一节气", day.details.nextSolarTerm, onClick = openField)
            DetailRow("星宿歌诀", day.details.starMansionVerse, onClick = openField)
        }
    }
}

@Composable
private fun DailyInfoGroupCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(22.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
private fun CompactDetailPair(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    onCellClick: ((String, String) -> Unit)? = null,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CompactDetailCell(leftLabel, leftValue, Modifier.weight(1f), onCellClick)
        CompactDetailCell(rightLabel, rightValue, Modifier.weight(1f), onCellClick)
    }
}

@Composable
private fun CompactDetailCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onCellClick: ((String, String) -> Unit)? = null,
) {
    val isYellowDeity = label == "十二天神" && value.contains("黄道")
    Surface(
        modifier = if (onCellClick != null) {
            modifier.clip(RoundedCornerShape(14.dp)).clickable { onCellClick(label, value) }
        } else {
            modifier
        },
        shape = RoundedCornerShape(14.dp),
        color = if (isYellowDeity) Color(0xFFFFF3D1) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
        border = if (isYellowDeity) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0B354)) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isYellowDeity) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (onCellClick != null) {
                    Text(
                        text = "详解 ›",
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.62f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Text(
                text = value.ifBlank { "无" },
                color = if (isYellowDeity) Color(0xFF8F1622) else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isYellowDeity) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveGodsRow(
    label: String,
    gods: List<String>,
    isAuspicious: Boolean,
    onGodClick: (String) -> Unit,
) {
    val accent = if (isAuspicious) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
    ) {
        val isEn = LocalAppLanguage.current == ResolvedLanguage.EN
        val chipsContent: @Composable (Modifier) -> Unit = { flowModifier ->
            if (gods.isEmpty()) {
                Text("无", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            } else {
                FlowRow(
                    modifier = flowModifier,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    gods.forEach { god ->
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onGodClick(god) },
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.11f),
                        ) {
                            Text(
                                text = god,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
        if (isEn) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(text = label, color = accent, style = MaterialTheme.typography.labelLarge)
                chipsContent(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.defaultMinSize(minWidth = 62.dp),
                    color = accent,
                    style = MaterialTheme.typography.labelLarge,
                )
                chipsContent(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    colorGanzhi: Boolean = false,
    onClick: ((String, String) -> Unit)? = null,
) {
    Surface(
        modifier = if (onClick != null) {
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onClick(label, value) }
        } else {
            Modifier.fillMaxWidth()
        },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
    ) {
        if (LocalAppLanguage.current == ResolvedLanguage.EN) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
                if (colorGanzhi) {
                    GanzhiText(
                        text = value.ifBlank { "无" },
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        text = value.ifBlank { "无" },
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = label,
                    modifier = Modifier.defaultMinSize(minWidth = 62.dp),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                )
                if (colorGanzhi) {
                    GanzhiText(
                        text = value.ifBlank { "无" },
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        text = value.ifBlank { "无" },
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyLuckSection(hours: List<AlmanacHour>) {
    var selectedHour by remember { mutableStateOf<AlmanacHour?>(null) }
    var selectedHourTerm by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    selectedHour?.let { hour ->
        HourDetailDialog(
            hour = hour,
            onTermClick = { term, suitable -> selectedHourTerm = term to suitable },
            onDismiss = { selectedHour = null },
        )
    }
    selectedHourTerm?.let { (term, suitable) ->
        EncyclopediaEntryDialog(
            rawEntry = EncyclopediaEntry(
                title = "时辰${if (suitable) "宜" else "忌"} · $term",
                badge = if (suitable) "时辰宜事" else "时辰忌事",
                summary = YijiTermGlossary.meaningOf(term),
                currentDetail = "本条属于具体两个小时时辰内的用事细则参考。",
                referenceNote = "日常行事以“当日宜忌”为主纲，时辰宜忌用于婚礼迎亲、安床、点火开市等讲究具体吉时的场景。",
            ),
            onDismiss = { selectedHourTerm = null },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(title = "十二时辰详览", subtitle = "含早晚子时 · 点击卡片看详解")
        LazyRow(
            contentPadding = PaddingValues(end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(hours, key = { "${it.label}-${it.timeRange}" }) { hour ->
                val accent = when (hour.luck) {
                    HourLuck.AUSPICIOUS -> MaterialTheme.colorScheme.secondary
                    HourLuck.NEUTRAL -> MaterialTheme.colorScheme.tertiary
                    HourLuck.INAUSPICIOUS -> MaterialTheme.colorScheme.primary
                }
                val label = when (hour.luck) {
                    HourLuck.AUSPICIOUS -> "吉"
                    HourLuck.NEUTRAL -> "平"
                    HourLuck.INAUSPICIOUS -> "凶"
                }
                val isEnHour = LocalAppLanguage.current == ResolvedLanguage.EN
                if (isEnHour) {
                    Surface(
                        modifier = Modifier
                            .width(276.dp)
                            .height(276.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedHour = hour },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    GanzhiText(
                                        text = "${hour.label} · ${hour.pillar}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = hour.timeRange,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                    )
                                }
                                Surface(shape = RoundedCornerShape(99.dp), color = accent.copy(alpha = 0.14f)) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                                        color = accent,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    val deityStr = listOf(hour.heavenlyDeity, hour.eclipticType).filter { it.isNotBlank() }.joinToString(" · ")
                                    val clashStr = listOf(hour.clash, hour.shaDirection).filter { it.isNotBlank() }.joinToString(" · ")
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Deity:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                                        Text(deityStr.ifBlank { "无" }, modifier = Modifier.weight(1f), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Clash:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                                        Text(clashStr.ifBlank { "无" }, modifier = Modifier.weight(1f), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Suitable", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(
                                        text = hour.suitable.joinToString("、").ifBlank { "无" },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Avoid", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(
                                        text = hour.avoid.joinToString("、").ifBlank { "无" },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text(
                                text = "Tap for full hourly details ›",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .width(224.dp)
                            .defaultMinSize(minHeight = 310.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedHour = hour },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GanzhiText("${hour.label} · ${hour.pillar}", modifier = Modifier.weight(1f).padding(end = 6.dp), style = MaterialTheme.typography.titleMedium)
                                Surface(shape = CircleShape, color = accent.copy(alpha = 0.12f)) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        color = accent,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            Text(hour.timeRange, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            HourDetailLine("天神", listOf(hour.heavenlyDeity, hour.eclipticType).filter { it.isNotBlank() }.joinToString(" · "))
                            HourDetailLine("冲煞", listOf(hour.clash, hour.shaDirection).filter { it.isNotBlank() }.joinToString(" · "))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            HourDetailLine("宜", hour.suitable.joinToString("、").ifBlank { "无" }, MaterialTheme.colorScheme.secondary)
                            HourDetailLine("忌", hour.avoid.joinToString("、").ifBlank { "无" }, MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourDetailLine(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Text(label, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        Text(value.ifBlank { "无" }, modifier = Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun HourShenshaSection(result: HourShenshaResult) {
    var selected by remember {
        mutableStateOf<Pair<HourAuspiciousSpirits, AuspiciousSpiritMatch>?>(null)
    }
    selected?.let { (hour, spirit) ->
        HourShenshaDialog(
            hour = hour,
            spirit = spirit,
            onDismiss = { selected = null },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(
            title = "时辰吉神",
            subtitle = "点击吉神查看说明",
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (result.matchedHours.isEmpty()) {
                        "今日十二时辰没有命中常用吉神"
                    } else {
                        "今日命中 ${result.matchedHours.size} 个时辰，点击吉神查看依据"
                    },
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (result.matchedHours.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(result.matchedHours, key = { "${it.hourLabel}-${it.pillar}" }) { hour ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(hour.hourLabel, style = MaterialTheme.typography.titleMedium)
                            GanzhiText(
                                text = "${hour.timeRange} · ${hour.pillar}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                            )
                            hour.spirits.forEach { spirit ->
                                Surface(
                                    modifier = Modifier.clickable { selected = hour to spirit },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = spirit.name,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = "查看${spirit.name}解释",
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HourShenshaDialog(
    hour: HourAuspiciousSpirits,
    spirit: AuspiciousSpiritMatch,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        icon = {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondary) {
                Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Text("吉", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        },
        title = { Text("${hour.hourLabel} · ${spirit.name}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                GanzhiText(
                    text = "${hour.timeRange}｜${hour.pillar}时",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(spirit.meaning, style = MaterialTheme.typography.bodyLarge)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                Text("命中依据：${spirit.evidence}", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@Composable
private fun EncyclopediaEntryDialog(
    rawEntry: EncyclopediaEntry,
    onDismiss: () -> Unit,
) {
    val entry = AppLocalization.localizeEncyclopedia(rawEntry, LocalAppLanguage.current)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = entry.badge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
                    Text("详细解读", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(entry.currentDetail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                if (entry.referenceNote.isNotBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
                    Text("传统与现代参考", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(entry.referenceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HourDetailDialog(
    hour: AlmanacHour,
    onTermClick: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val rawHourEntry = remember(hour) { AlmanacEncyclopedia.explainHour(hour) }
    val entry = AppLocalization.localizeEncyclopedia(rawHourEntry, LocalAppLanguage.current)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = entry.badge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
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
                modifier = Modifier.heightIn(max = 450.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(entry.summary, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
                Text("时辰冲煞：${hour.clash} · ${hour.shaDirection}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                if (hour.suitable.isNotEmpty()) {
                    Text("点击“宜”词条查看释义：", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        hour.suitable.forEach { term ->
                            Surface(
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onTermClick(term, true) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                            ) {
                                Text(term, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (hour.avoid.isNotEmpty()) {
                    Text("点击“忌”词条查看释义：", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        hour.avoid.forEach { term ->
                            Surface(
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onTermClick(term, false) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            ) {
                                Text(term, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
                Text(entry.referenceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("知道了") } },
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    if (LocalAppLanguage.current == ResolvedLanguage.EN) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.size(12.dp))
            Button(onClick = onRetry) { Text("重试") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HuangliDatePicker(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.toEpochDay() * MILLIS_PER_DAY,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onConfirm(date)
                    }
                },
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

private fun weekLabel(date: LocalDate, longName: Boolean = false): String {
    val label = when (date.dayOfWeek.value) {
        1 -> "一"
        2 -> "二"
        3 -> "三"
        4 -> "四"
        5 -> "五"
        6 -> "六"
        else -> "日"
    }
    return if (longName) "星期$label" else "周$label"
}

private const val MILLIS_PER_DAY = 86_400_000L
private val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    val date = LocalDate.of(2026, 9, 4)
    HuangliTheme {
        HomeScreen(
            uiState = HuangliUiState(
                selectedDate = date,
                selectedDay = previewDay(date),
                isLoading = false,
            ),
            contentPadding = PaddingValues(),
            displayName = "",
            onSelectDate = {},
            onPreviousDay = {},
            onNextDay = {},
            onToday = {},
        )
    }
}

private fun previewDay(date: LocalDate) = AlmanacDay(
    date = date,
    lunarDate = LunarDate(2026, 7, 23, false, "七月廿三"),
    ganzhi = Ganzhi("丙午", "丙申", "辛巳"),
    zodiac = "马",
    solarTerm = null,
    festivals = emptyList(),
    taoFestivals = listOf(
        ReligiousFestival("暗戊日", "按月份查固定地支所定的道历日期。", "农历七月廿三命中暗戊。"),
        ReligiousFestival("天师张大真人圣诞", "道教历表收录的纪念日。", "农历七月廿三。"),
    ),
    buddhistFestivals = listOf(
        ReligiousFestival("十斋日", "每月十个固定斋日之一。", "农历七月廿三。"),
        ReligiousFestival("六斋日", "每月六个固定斋日之一。", "农历七月廿三。"),
    ),
    details = DailyAlmanacDetails(
        taoDateText = "4723年七月廿三",
        buddhistDateText = "2570年七月廿三",
        constellation = "处女座",
        starMansion = "胃鼠（吉）",
        dayFetalGod = "仓库碓外西北",
        monthFetalGod = "占碓磨",
        liuYao = "赤口",
        dayLu = "亥命互禄",
        nineStar = "三碧木天玑",
        twelveDuty = "开",
        moonPhase = "有明月",
        julianDay = "2461288.5",
        threeYuanNineYun = "下元九运",
        previousSolarTerm = "处暑（2026-08-23 10:18:46）",
        nextSolarTerm = "白露（2026-09-07 22:41:13）",
        seasonalPeriod = "无",
        twelveDeity = "白虎（黑道）凶",
        auspiciousGods = listOf("月德", "天德", "月恩"),
        inauspiciousGods = listOf("灾煞", "天火", "白虎"),
        phenology = "鸿雁来",
        starMansionVerse = "胃星造作事如何，家贵荣华喜气多。",
    ),
    yiji = previewYiji(),
    clash = "冲猪",
    shaDirection = "煞东",
    pengZu = listOf("辛不合酱主人不尝", "巳不远行财物伏藏"),
    luckyDirections = listOf("喜神西南", "财神正东", "福神西北"),
    hours = listOf(
        AlmanacHour("子时", "23–01", HourLuck.AUSPICIOUS),
        AlmanacHour("丑时", "01–03", HourLuck.NEUTRAL),
        AlmanacHour("寅时", "03–05", HourLuck.INAUSPICIOUS),
    ),
    hourShensha = HourShenshaResult(
        matchedHours = listOf(
            HourAuspiciousSpirits(
                "寅时",
                "03:00–04:59",
                "庚寅",
                listOf(
                    AuspiciousSpiritMatch(
                        "天乙贵人",
                        "传统上象征得人扶助、遇事较易得到调解或转圜。",
                        "日干辛查时支：辛日天乙贵人在午、寅，本时支为寅。",
                        "tianyi-day-stem-hour-branch",
                    ),
                ),
            ),
        ),
        metadata = HourShenshaMetadata(
            "common-auspicious-shensha-v2",
            "2.0.0",
            "以年干支、节令月柱、日干支查候选时柱。",
            "本版收录19类常用吉神，规则存在流派差异，仅供传统文化参考。",
            listOf("天乙贵人", "太极贵人", "天德贵人", "月德贵人"),
        ),
    ),
    metadata = AlmanacMetadata(
        sourceName = "Tyme4j",
        algorithmVersion = "1.5.1",
        ruleSetVersion = "tyme-day-taboo-1.5.1",
        isMockData = false,
        sourceUrl = "https://github.com/6tail/tyme4j",
        calendarBasis = "Asia/Shanghai 民用日；立春换年，节令换月。",
        license = "MIT",
        notice = "宜忌仅供传统文化参考",
    ),
)

private fun previewYiji(): YijiResult {
    val suitable = listOf("祭祀", "出行", "会友", "纳财")
    val avoid = listOf("动土", "安葬", "远迁")
    return YijiResult(
        decisions = suitable.map { name ->
            YijiDecision(name, YijiVerdict.SUITABLE, RuleEvidence("preview:yi:$name", "预览", "Tyme4j", 100))
        } + avoid.map { name ->
            YijiDecision(name, YijiVerdict.AVOID, RuleEvidence("preview:ji:$name", "预览", "Tyme4j", 200))
        },
        metadata = YijiRuleMetadata(
            ruleSetId = "tyme-day-taboo-1.5.1",
            providerName = "Tyme4j Taboo.dayTaboo",
            version = "1.5.1",
            sourceUrl = "https://github.com/6tail/tyme4j",
            lookupKey = "月支申 × 日柱辛巳",
            method = "节令月支 × 日柱查固定表",
            conflictPolicy = "去重；同项冲突时忌优先；未命中不推断。",
            caveat = "不同通书流派可能不同，仅供文化参考。",
        ),
    )
}
