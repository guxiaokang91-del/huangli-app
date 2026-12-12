package com.example.huangli.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.huangli.MainActivity
import com.example.huangli.R
import com.example.huangli.data.AppContainer
import com.example.huangli.domain.model.HourLuck
import com.example.huangli.domain.model.WidgetVisualTheme
import com.example.huangli.domain.model.YijiVerdict
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.EnDomainDictionaries
import com.example.huangli.ui.i18n.ResolvedLanguage
import com.example.huangli.ui.i18n.localizedText
import com.example.huangli.ui.i18n.resolveAuto
import com.example.huangli.ui.i18n.trLang
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class WidgetLayoutKind(
    val displayTitle: String,
    val gridBadge: String,
    val subtitle: String,
) {
    CLASSIC_4X2("经典通书横卡", "4×2", "左历右书双栏满宽，宜忌方位一屏尽览"),
    SQUARE_2X2("岁时台历方卡", "2×2", "精致东方手撕台历，小巧百搭不占空间"),
    SCHEDULE_4X3("黄历日程大卡", "4×3", "黄历宜忌、今日吉时与待办清单一体看板"),
}

enum class PinWidgetOutcome {
    PINNED_DIRECTLY,
    SYSTEM_DIALOG_SHOWN,
    BLOCKED_OR_UNSUPPORTED,
}

private data class WidgetThemePalette(
    val cardBgRes: Int,
    val leftBgRes: Int,
    val topBgRes: Int,
    val pillBgRes: Int,
    val bodyPrimaryText: Int,
    val bodySecondaryText: Int,
    val accentText: Int,
    val pillText: Int,
    val squareBigDayText: Int,
    val dividerColor: Int,
)

private fun WidgetVisualTheme.palette(): WidgetThemePalette = when (this) {
    WidgetVisualTheme.VERMILION_GOLD -> WidgetThemePalette(
        cardBgRes = R.drawable.widget_card_vermilion,
        leftBgRes = R.drawable.widget_left_vermilion,
        topBgRes = R.drawable.widget_top_vermilion,
        pillBgRes = R.drawable.widget_pill_light,
        bodyPrimaryText = 0xFF28201C.toInt(),
        bodySecondaryText = 0xFF63544B.toInt(),
        accentText = 0xFF8E1B20.toInt(),
        pillText = 0xFF8E1B20.toInt(),
        squareBigDayText = 0xFF8E1B20.toInt(),
        dividerColor = 0x268E6F56,
    )
    WidgetVisualTheme.OBSIDIAN_GOLD -> WidgetThemePalette(
        cardBgRes = R.drawable.widget_card_obsidian,
        leftBgRes = R.drawable.widget_left_obsidian,
        topBgRes = R.drawable.widget_top_obsidian,
        pillBgRes = R.drawable.widget_pill_dark,
        bodyPrimaryText = 0xFFF5EFE3.toInt(),
        bodySecondaryText = 0xFFB8AFA0.toInt(),
        accentText = 0xFFE8C478.toInt(),
        pillText = 0xFFFFE5AD.toInt(),
        squareBigDayText = 0xFFFFE29E.toInt(),
        dividerColor = 0x33FFE29A,
    )
    WidgetVisualTheme.CELADON_JADE -> WidgetThemePalette(
        cardBgRes = R.drawable.widget_card_celadon,
        leftBgRes = R.drawable.widget_left_celadon,
        topBgRes = R.drawable.widget_top_celadon,
        pillBgRes = R.drawable.widget_pill_light,
        bodyPrimaryText = 0xFF1E2D2B.toInt(),
        bodySecondaryText = 0xFF526965.toInt(),
        accentText = 0xFF1D5A54.toInt(),
        pillText = 0xFF1D5A54.toInt(),
        squareBigDayText = 0xFF1D5A54.toInt(),
        dividerColor = 0x26296B64,
    )
    WidgetVisualTheme.FROSTED_GLASS -> WidgetThemePalette(
        cardBgRes = R.drawable.widget_card_glass,
        leftBgRes = R.drawable.widget_left_glass,
        topBgRes = R.drawable.widget_top_glass,
        pillBgRes = R.drawable.widget_pill_dark,
        bodyPrimaryText = 0xFFFFFFFF.toInt(),
        bodySecondaryText = 0xFFDCE3EE.toInt(),
        accentText = 0xFFFFE094.toInt(),
        pillText = 0xFFFFF0C4.toInt(),
        squareBigDayText = 0xFFFFF6DF.toInt(),
        dividerColor = 0x33FFFFFF,
    )
}

abstract class BaseHuangliWidgetProvider(
    private val layoutKind: WidgetLayoutKind,
) : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            HuangliAppWidgetProvider.ACTION_WIDGET_PINNED -> {
                HuangliAppWidgetProvider.onPinnedBroadcastReceived(context)
            }
            in HuangliAppWidgetProvider.EXTRA_REFRESH_ACTIONS -> {
                HuangliAppWidgetProvider.syncInstalledCount(context)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.Default).launch {
                    try {
                        HuangliAppWidgetProvider.refreshAllInstalledSync(context.applicationContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        HuangliAppWidgetProvider.syncInstalledCount(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        HuangliAppWidgetProvider.syncInstalledCount(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        HuangliAppWidgetProvider.syncInstalledCount(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val views = HuangliAppWidgetProvider.buildRemoteViewsForKind(appContext, layoutKind, newOptions)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        HuangliAppWidgetProvider.syncInstalledCount(context)
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                appWidgetIds.forEach { widgetId ->
                    val options = runCatching { appWidgetManager.getAppWidgetOptions(widgetId) }.getOrNull()
                    val views = HuangliAppWidgetProvider.buildRemoteViewsForKind(appContext, layoutKind, options)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class HuangliSquareWidgetProvider : BaseHuangliWidgetProvider(WidgetLayoutKind.SQUARE_2X2)

class HuangliScheduleWidgetProvider : BaseHuangliWidgetProvider(WidgetLayoutKind.SCHEDULE_4X3)

class HuangliAppWidgetProvider : BaseHuangliWidgetProvider(WidgetLayoutKind.CLASSIC_4X2) {

    companion object {
        const val EXTRA_WIDGET_ACTION = "com.example.huangli.extra.WIDGET_ACTION"
        const val ACTION_WIDGET_PINNED = "com.example.huangli.action.WIDGET_PINNED"
        const val ACTION_OPEN_TODAY = "open_today"
        const val ACTION_QUICK_ADD_NOTE = "quick_add_note"
        const val ACTION_QUICK_ADD_LEDGER = "quick_add_ledger"

        private val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")
        internal val EXTRA_REFRESH_ACTIONS = setOf(
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
        )

        private val DIRECT_PIN_UNSUPPORTED_LAUNCHERS = setOf(
            "com.bbk.launcher2",
            "com.vivo.launcher",
            "com.huawei.android.launcher",
            "com.hihonor.android.launcher",
        )

        private val mutableInstalledCount = MutableStateFlow(0)
        val installedWidgetCount: StateFlow<Int> = mutableInstalledCount
        private val pinnedCallbackSeq = MutableStateFlow(0)

        private fun providerClassFor(kind: WidgetLayoutKind): Class<out AppWidgetProvider> = when (kind) {
            WidgetLayoutKind.CLASSIC_4X2 -> HuangliAppWidgetProvider::class.java
            WidgetLayoutKind.SQUARE_2X2 -> HuangliSquareWidgetProvider::class.java
            WidgetLayoutKind.SCHEDULE_4X3 -> HuangliScheduleWidgetProvider::class.java
        }

        internal fun onPinnedBroadcastReceived(context: Context) {
            pinnedCallbackSeq.value += 1
            syncInstalledCount(context)
            notifyUpdate(context)
            val lang = AppContainer.personalizationRepository(context).state.value.language.resolveAuto()
            Toast.makeText(
                context.applicationContext,
                trLang(
                    lang,
                    "已添加「每日黄历」小组件到手机桌面",
                    "Daily Almanac widget added to Home Screen",
                    "已添加「每日黃曆」小組件到手機桌面",
                ),
                Toast.LENGTH_SHORT,
            ).show()
        }

        fun isDirectPinBlockedByLauncher(context: Context): Boolean {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = runCatching {
                context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrNull()
            val launcherPkg = resolved?.activityInfo?.packageName.orEmpty()
            return launcherPkg in DIRECT_PIN_UNSUPPORTED_LAUNCHERS
        }

        fun syncInstalledCount(context: Context): Int {
            val appContext = context.applicationContext
            val total = runCatching {
                val manager = AppWidgetManager.getInstance(appContext)
                WidgetLayoutKind.entries.sumOf { kind ->
                    manager.getAppWidgetIds(ComponentName(appContext, providerClassFor(kind))).size
                }
            }.getOrDefault(0)
            mutableInstalledCount.value = total
            return total
        }

        fun notifyUpdate(context: Context) {
            val appContext = context.applicationContext
            val count = syncInstalledCount(appContext)
            if (count <= 0) return
            CoroutineScope(Dispatchers.Default).launch {
                runCatching { refreshAllInstalledSync(appContext) }
            }
        }

        internal suspend fun refreshAllInstalledSync(appContext: Context) {
            val manager = AppWidgetManager.getInstance(appContext)
            WidgetLayoutKind.entries.forEach { kind ->
                val ids = manager.getAppWidgetIds(ComponentName(appContext, providerClassFor(kind)))
                ids.forEach { id ->
                    val options = runCatching { manager.getAppWidgetOptions(id) }.getOrNull()
                    val views = buildRemoteViewsForKind(appContext, kind, options)
                    manager.updateAppWidget(id, views)
                }
            }
        }

        suspend fun requestPinWithVerification(
            activity: ComponentActivity,
            kind: WidgetLayoutKind = WidgetLayoutKind.CLASSIC_4X2,
        ): PinWidgetOutcome {
            val appContext = activity.applicationContext
            if (isDirectPinBlockedByLauncher(appContext)) {
                return PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED
            }
            val manager = AppWidgetManager.getInstance(appContext)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !manager.isRequestPinAppWidgetSupported) {
                return PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED
            }

            val previewViews = withContext(Dispatchers.Default) {
                runCatching { buildRemoteViewsForKind(appContext, kind, null) }.getOrNull()
            }

            return withContext(Dispatchers.Main.immediate) {
                val provider = ComponentName(appContext, providerClassFor(kind))
                val beforeCount = syncInstalledCount(appContext)
                val beforeSeq = pinnedCallbackSeq.value
                var pausedForSystemSheet = false

                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        pausedForSystemSheet = true
                    }
                }
                activity.lifecycle.addObserver(observer)
                try {
                    val extras = Bundle().apply {
                        if (previewViews != null) {
                            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
                        }
                    }
                    val callbackIntent = Intent(appContext, HuangliAppWidgetProvider::class.java).apply {
                        action = ACTION_WIDGET_PINNED
                    }
                    val callbackFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                    val successCallback = PendingIntent.getBroadcast(
                        appContext,
                        4099 + kind.ordinal,
                        callbackIntent,
                        callbackFlags,
                    )

                    val accepted = runCatching {
                        manager.requestPinAppWidget(provider, extras, successCallback)
                    }.getOrDefault(false)

                    if (!accepted) {
                        return@withContext PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED
                    }

                    repeat(5) {
                        delay(150L)
                        val nowCount = syncInstalledCount(appContext)
                        if (nowCount > beforeCount || pinnedCallbackSeq.value > beforeSeq) {
                            notifyUpdate(appContext)
                            return@withContext PinWidgetOutcome.PINNED_DIRECTLY
                        }
                        if (pausedForSystemSheet) {
                            return@withContext PinWidgetOutcome.SYSTEM_DIALOG_SHOWN
                        }
                    }

                    val finalCount = syncInstalledCount(appContext)
                    when {
                        finalCount > beforeCount || pinnedCallbackSeq.value > beforeSeq -> {
                            notifyUpdate(appContext)
                            PinWidgetOutcome.PINNED_DIRECTLY
                        }
                        pausedForSystemSheet -> PinWidgetOutcome.SYSTEM_DIALOG_SHOWN
                        else -> PinWidgetOutcome.BLOCKED_OR_UNSUPPORTED
                    }
                } finally {
                    activity.lifecycle.removeObserver(observer)
                }
            }
        }

        fun openShortcutPermissionSettings(context: Context) {
            val pkg = context.packageName
            val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
            val candidates = buildList {
                if ("xiaomi" in manufacturer || "redmi" in manufacturer || "poco" in manufacturer) {
                    add(
                        Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                            setClassName(
                                "com.miui.securitycenter",
                                "com.miui.permcenter.permissions.PermissionsEditorActivity",
                            )
                            putExtra("extra_pkgname", pkg)
                        },
                    )
                    add(
                        Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                            putExtra("extra_pkgname", pkg)
                        },
                    )
                }
                if ("oppo" in manufacturer || "realme" in manufacturer || "oneplus" in manufacturer) {
                    add(
                        Intent().apply {
                            setClassName(
                                "com.coloros.safecenter",
                                "com.coloros.privacypermissionsentry.PermissionTopActivity",
                            )
                        },
                    )
                }
                if ("vivo" in manufacturer || "iqoo" in manufacturer) {
                    add(
                        Intent().apply {
                            setClassName(
                                "com.vivo.permissionmanager",
                                "com.vivo.permissionmanager.activity.SoftPermissionDetailActivity",
                            )
                            putExtra("packagename", pkg)
                        },
                    )
                    add(
                        Intent().apply {
                            setClassName(
                                "com.iqoo.secure",
                                "com.iqoo.secure.ui.phoneoptimize.SoftwareManagerActivity",
                            )
                        },
                    )
                }
                add(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", pkg, null)
                    },
                )
            }
            for (intent in candidates) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(intent) }.isSuccess) {
                    return
                }
            }
        }

        fun goToHomeScreen(context: Context) {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { context.startActivity(homeIntent) }
        }

        internal suspend fun buildRemoteViewsForKind(
            context: Context,
            kind: WidgetLayoutKind,
            options: Bundle? = null,
        ): RemoteViews = when (kind) {
            WidgetLayoutKind.CLASSIC_4X2 -> buildClassic4x2Views(context, options)
            WidgetLayoutKind.SQUARE_2X2 -> buildSquare2x2Views(context)
            WidgetLayoutKind.SCHEDULE_4X3 -> buildSchedule4x3Views(context)
        }

        private suspend fun buildClassic4x2Views(context: Context, options: Bundle?): RemoteViews {
            val minWidthDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0
            val maxWidthDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0) ?: 0
            val effectiveWidthDp = maxOf(minWidthDp, maxWidthDp).let { if (it <= 0) 320 else it }
            val isCompact = effectiveWidthDp < 255

            val prefs = AppContainer.personalizationRepository(context).state.value
            val lang = prefs.language.resolveAuto()
            val palette = prefs.widgetTheme.palette()
            val lockEnabled = AppContainer.appLockRepository(context).state.value.isEnabled
            val today = LocalDate.now(CHINA_ZONE)
            val day = runCatching { AppContainer.almanacRepository.getDay(today) }.getOrNull()
            val todayNotes = AppContainer.dailyRecordsRepository(context).state.value.notes
                .filter { it.date == today && !it.isCompleted }

            val views = RemoteViews(context.packageName, R.layout.widget_huangli_today)
            views.setInt(R.id.widget_root, "setBackgroundResource", palette.cardBgRes)
            views.setInt(R.id.widget_left_panel, "setBackgroundResource", palette.leftBgRes)
            views.setInt(R.id.widget_btn_note, "setBackgroundResource", palette.pillBgRes)
            views.setInt(R.id.widget_btn_ledger, "setBackgroundResource", palette.pillBgRes)

            views.setTextColor(R.id.widget_pillars_line, palette.bodySecondaryText)
            views.setTextColor(R.id.widget_yi_text, palette.bodyPrimaryText)
            views.setTextColor(R.id.widget_ji_text, palette.bodySecondaryText)
            views.setTextColor(R.id.widget_note_line, palette.accentText)
            views.setTextColor(R.id.widget_btn_note, palette.pillText)
            views.setTextColor(R.id.widget_btn_ledger, palette.pillText)

            views.setTextViewText(R.id.widget_day_num, today.dayOfMonth.toString())
            views.setTextViewTextSize(R.id.widget_day_num, TypedValue.COMPLEX_UNIT_SP, if (isCompact) 32f else 38f)

            val solarCompact = if (lang == ResolvedLanguage.EN) {
                today.format(DateTimeFormatter.ofPattern("MMM d · EEE", Locale.ENGLISH))
            } else {
                val wk = AppLocalization.localize(today.format(DateTimeFormatter.ofPattern("EEE", Locale.SIMPLIFIED_CHINESE)), lang)
                "${"%02d.%02d".format(today.monthValue, today.dayOfMonth)} $wk"
            }
            views.setTextViewText(R.id.widget_solar_sub, solarCompact)

            views.setTextViewText(R.id.widget_btn_note, trLang(lang, "+记事", "+Note", "+記事"))
            views.setTextViewText(R.id.widget_btn_ledger, trLang(lang, "+记账", "+Log", "+記帳"))
            views.setTextViewText(R.id.widget_yi_badge, trLang(lang, "宜", "Good", "宜"))
            views.setTextViewText(R.id.widget_ji_badge, trLang(lang, "忌", "Avoid", "忌"))

            if (day != null) {
                val sealText = if (lang == ResolvedLanguage.EN) {
                    val st = day.solarTerm?.takeIf { it.isNotBlank() }
                        ?.let { AppLocalization.localize(it, lang).removePrefix("Start of ") }
                    if (!st.isNullOrBlank() && st.length <= 12) {
                        st
                    } else {
                        "${EnDomainDictionaries.pillarEn(day.ganzhi.year)} Yr"
                    }
                } else {
                    val badgeRaw = day.solarTerm?.takeIf { it.isNotBlank() }
                        ?: day.festivals.firstOrNull()
                        ?: "${day.ganzhi.year}年"
                    AppLocalization.localize(badgeRaw, lang)
                }
                views.setTextViewText(R.id.widget_left_badge, sealText)

                val shortLunar = if (lang == ResolvedLanguage.EN) {
                    "Lunar M${day.lunarDate.month}·D${day.lunarDate.day}"
                } else {
                    AppLocalization.localize(day.lunarDate.displayText, lang)
                }
                views.setTextViewText(R.id.widget_lunar_title, shortLunar)
                views.setTextViewTextSize(
                    R.id.widget_lunar_title,
                    TypedValue.COMPLEX_UNIT_SP,
                    if (lang == ResolvedLanguage.EN) 11f else 13.5f,
                )

                val pillarsText = if (lang == ResolvedLanguage.EN) {
                    if (isCompact) {
                        "${EnDomainDictionaries.pillarEn(day.ganzhi.day)} Day"
                    } else {
                        "${EnDomainDictionaries.pillarEn(day.ganzhi.month)} · ${EnDomainDictionaries.pillarEn(day.ganzhi.day)} Day"
                    }
                } else {
                    val pillarsRaw = if (isCompact) {
                        "${day.ganzhi.day}日"
                    } else {
                        "${day.ganzhi.month}月 · ${day.ganzhi.day}日"
                    }
                    AppLocalization.localize(pillarsRaw, lang)
                }
                views.setTextViewText(R.id.widget_pillars_line, pillarsText)

                val sep = if (lang == ResolvedLanguage.EN) ", " else " · "
                val noneWord = trLang(lang, "无", "None", "無")
                val maxItems = if (isCompact) 4 else 6
                val yiItems = day.yiji.decisions
                    .filter { it.verdict == YijiVerdict.SUITABLE }
                    .take(maxItems)
                    .map { AppLocalization.localize(it.displayName, lang) }
                val jiItems = day.yiji.decisions
                    .filter { it.verdict == YijiVerdict.AVOID }
                    .take(maxItems)
                    .map { AppLocalization.localize(it.displayName, lang) }
                views.setTextViewText(R.id.widget_yi_text, yiItems.joinToString(sep).ifBlank { noneWord })
                views.setTextViewText(R.id.widget_ji_text, jiItems.joinToString(sep).ifBlank { noneWord })

                val footerLine = if (todayNotes.isNotEmpty()) {
                    if (lockEnabled) {
                        trLang(
                            lang,
                            "🔒 今日有 ${todayNotes.size} 条待办记事",
                            "🔒 ${todayNotes.size} pending note(s) today",
                            "🔒 今日有 ${todayNotes.size} 條待辦記事",
                        )
                    } else {
                        val first = todayNotes.first()
                        val more = if (todayNotes.size > 1) " (+${todayNotes.size - 1})" else ""
                        "📌 ${first.title}$more"
                    }
                } else {
                    val dirs = day.luckyDirections.take(2).joinToString(" · ") { AppLocalization.localize(it, lang) }
                    val clash = listOf(day.clash, day.shaDirection).filter { it.isNotBlank() }
                        .joinToString("") { AppLocalization.localize(it, lang) }
                    listOfNotNull(
                        dirs.takeIf { it.isNotBlank() }?.let { "✦ $it" },
                        clash.takeIf { it.isNotBlank() },
                    ).joinToString("  |  ")
                }
                views.setTextViewText(R.id.widget_note_line, footerLine)
                views.setViewVisibility(R.id.widget_note_line, if (footerLine.isNotBlank()) View.VISIBLE else View.GONE)
            }

            views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent(context, 4001, ACTION_OPEN_TODAY))
            views.setOnClickPendingIntent(R.id.widget_btn_note, launchPendingIntent(context, 4002, ACTION_QUICK_ADD_NOTE))
            views.setOnClickPendingIntent(R.id.widget_btn_ledger, launchPendingIntent(context, 4003, ACTION_QUICK_ADD_LEDGER))
            return views
        }

        private suspend fun buildSquare2x2Views(context: Context): RemoteViews {
            val prefs = AppContainer.personalizationRepository(context).state.value
            val lang = prefs.language.resolveAuto()
            val palette = prefs.widgetTheme.palette()
            val today = LocalDate.now(CHINA_ZONE)
            val day = runCatching { AppContainer.almanacRepository.getDay(today) }.getOrNull()

            val views = RemoteViews(context.packageName, R.layout.widget_huangli_square)
            views.setInt(R.id.widget_sq_root, "setBackgroundResource", palette.cardBgRes)
            views.setInt(R.id.widget_sq_header, "setBackgroundResource", palette.topBgRes)
            views.setTextColor(R.id.widget_sq_day_num, palette.squareBigDayText)
            views.setTextColor(R.id.widget_sq_lunar, palette.bodyPrimaryText)
            views.setTextColor(R.id.widget_sq_yi_text, palette.bodyPrimaryText)
            views.setTextColor(R.id.widget_sq_ji_text, palette.bodySecondaryText)

            val topSolar = if (lang == ResolvedLanguage.EN) {
                today.format(DateTimeFormatter.ofPattern("MMM · EEE", Locale.ENGLISH))
            } else {
                AppLocalization.localize(today.format(DateTimeFormatter.ofPattern("M月 · EEE", Locale.SIMPLIFIED_CHINESE)), lang)
            }
            views.setTextViewText(R.id.widget_sq_solar_top, topSolar)
            views.setTextViewText(R.id.widget_sq_day_num, today.dayOfMonth.toString())
            views.setTextViewText(R.id.widget_sq_yi_badge, trLang(lang, "宜", "Good", "宜"))
            views.setTextViewText(R.id.widget_sq_ji_badge, trLang(lang, "忌", "Avoid", "忌"))

            if (day != null) {
                val sealText = if (lang == ResolvedLanguage.EN) {
                    "${EnDomainDictionaries.pillarEn(day.ganzhi.day)} Day"
                } else {
                    val badge = day.solarTerm?.takeIf { it.isNotBlank() } ?: "${day.ganzhi.day}日"
                    AppLocalization.localize(badge, lang)
                }
                views.setTextViewText(R.id.widget_sq_pillar_badge, sealText)

                val sqLunar = if (lang == ResolvedLanguage.EN) {
                    "Lunar ${if (day.lunarDate.isLeapMonth) "Lp " else ""}M${day.lunarDate.month} · D${day.lunarDate.day}"
                } else {
                    day.lunarDate.localizedText(lang)
                }
                views.setTextViewText(R.id.widget_sq_lunar, sqLunar)
                views.setTextViewTextSize(
                    R.id.widget_sq_lunar,
                    TypedValue.COMPLEX_UNIT_SP,
                    if (lang == ResolvedLanguage.EN) 11f else 12.5f,
                )

                val sep = if (lang == ResolvedLanguage.EN) ", " else " · "
                val noneWord = trLang(lang, "无", "None", "無")
                val yi = day.yiji.decisions.filter { it.verdict == YijiVerdict.SUITABLE }.take(3)
                    .joinToString(sep) { AppLocalization.localize(it.displayName, lang) }.ifBlank { noneWord }
                val ji = day.yiji.decisions.filter { it.verdict == YijiVerdict.AVOID }.take(3)
                    .joinToString(sep) { AppLocalization.localize(it.displayName, lang) }.ifBlank { noneWord }
                views.setTextViewText(R.id.widget_sq_yi_text, yi)
                views.setTextViewText(R.id.widget_sq_ji_text, ji)
            }

            views.setOnClickPendingIntent(R.id.widget_sq_root, launchPendingIntent(context, 4011, ACTION_OPEN_TODAY))
            return views
        }

        private suspend fun buildSchedule4x3Views(context: Context): RemoteViews {
            val prefs = AppContainer.personalizationRepository(context).state.value
            val lang = prefs.language.resolveAuto()
            val palette = prefs.widgetTheme.palette()
            val lockEnabled = AppContainer.appLockRepository(context).state.value.isEnabled
            val today = LocalDate.now(CHINA_ZONE)
            val localZone = ZoneId.systemDefault()
            val day = runCatching { AppContainer.almanacRepository.getDay(today) }.getOrNull()
            val upcomingNotes = AppContainer.dailyRecordsRepository(context).state.value.notes
                .filter { !it.isCompleted && !it.date.isBefore(today) }
                .sortedWith(compareByDescending<com.example.huangli.domain.model.CalendarNote> { it.isPinned }.thenBy { it.date })

            val views = RemoteViews(context.packageName, R.layout.widget_huangli_schedule)
            views.setInt(R.id.widget_sch_root, "setBackgroundResource", palette.cardBgRes)
            views.setInt(R.id.widget_sch_header, "setBackgroundResource", palette.topBgRes)
            views.setInt(R.id.widget_sch_divider, "setBackgroundColor", palette.dividerColor)
            views.setTextColor(R.id.widget_sch_yi_text, palette.bodyPrimaryText)
            views.setTextColor(R.id.widget_sch_ji_text, palette.bodySecondaryText)
            views.setTextColor(R.id.widget_sch_section_title, palette.accentText)
            views.setTextColor(R.id.widget_sch_good_hours, palette.bodySecondaryText)
            views.setTextColor(R.id.widget_sch_note_1, palette.bodyPrimaryText)
            views.setTextColor(R.id.widget_sch_note_2, palette.bodySecondaryText)

            views.setTextViewText(R.id.widget_sch_day_num, today.dayOfMonth.toString())
            views.setTextViewText(R.id.widget_sch_btn_note, trLang(lang, "+ 记事", "+ Note", "+ 記事"))
            views.setTextViewText(R.id.widget_sch_btn_ledger, trLang(lang, "+ 记账", "+ Log", "+ 記帳"))
            views.setTextViewText(R.id.widget_sch_yi_badge, trLang(lang, "宜", "Good", "宜"))
            views.setTextViewText(R.id.widget_sch_ji_badge, trLang(lang, "忌", "Avoid", "忌"))
            views.setTextViewText(
                R.id.widget_sch_section_title,
                trLang(lang, "今日日程与吉时", "Schedule & Good Hours", "今日日程與吉時"),
            )

            val solarBase = if (lang == ResolvedLanguage.EN) {
                today.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH))
            } else {
                AppLocalization.localize(today.format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.SIMPLIFIED_CHINESE)), lang)
            }

            if (day != null) {
                val schLunarLine = if (lang == ResolvedLanguage.EN) {
                    "Lunar ${if (day.lunarDate.isLeapMonth) "Lp " else ""}M${day.lunarDate.month} D${day.lunarDate.day} · ${EnDomainDictionaries.pillarEn(day.ganzhi.day)} Day"
                } else {
                    val lunarLabel = day.lunarDate.localizedText(lang)
                    val dayPillar = AppLocalization.localize("${day.ganzhi.year}年 · ${day.ganzhi.month}月 · ${day.ganzhi.day}日", lang)
                    "$lunarLabel · $dayPillar"
                }
                views.setTextViewText(R.id.widget_sch_lunar, schLunarLine)
                views.setTextViewTextSize(
                    R.id.widget_sch_lunar,
                    TypedValue.COMPLEX_UNIT_SP,
                    if (lang == ResolvedLanguage.EN) 13f else 14.5f,
                )

                val luckyDirs = day.luckyDirections.take(2).joinToString(" · ") { AppLocalization.localize(it, lang) }
                views.setTextViewText(
                    R.id.widget_sch_solar,
                    if (luckyDirs.isNotBlank()) "$solarBase  |  $luckyDirs" else solarBase,
                )

                val sep = if (lang == ResolvedLanguage.EN) ", " else " · "
                val noneWord = trLang(lang, "无", "None", "無")
                val yi = day.yiji.decisions.filter { it.verdict == YijiVerdict.SUITABLE }.take(7)
                    .joinToString(sep) { AppLocalization.localize(it.displayName, lang) }.ifBlank { noneWord }
                val ji = day.yiji.decisions.filter { it.verdict == YijiVerdict.AVOID }.take(7)
                    .joinToString(sep) { AppLocalization.localize(it.displayName, lang) }.ifBlank { noneWord }
                views.setTextViewText(R.id.widget_sch_yi_text, yi)
                views.setTextViewText(R.id.widget_sch_ji_text, ji)

                val goodHours = day.hours.filter { it.luck == HourLuck.AUSPICIOUS }
                    .take(5)
                    .joinToString(" ") { h ->
                        val rawBranch = h.pillar.takeLast(1).ifBlank { h.label.removeSuffix("时").takeLast(1) }
                        if (lang == ResolvedLanguage.EN) {
                            EnDomainDictionaries.BRANCHES[rawBranch] ?: EnDomainDictionaries.pillarEn(rawBranch)
                        } else {
                            AppLocalization.localize(h.label.removeSuffix("时"), lang)
                        }
                    }
                if (goodHours.isNotBlank()) {
                    views.setTextViewText(
                        R.id.widget_sch_good_hours,
                        trLang(lang, "吉时：$goodHours", "Good hrs: $goodHours", "吉時：$goodHours"),
                    )
                } else {
                    views.setTextViewText(R.id.widget_sch_good_hours, "")
                }
            } else {
                views.setTextViewText(R.id.widget_sch_solar, solarBase)
            }

            if (upcomingNotes.isEmpty()) {
                views.setTextViewText(
                    R.id.widget_sch_note_1,
                    trLang(
                        lang,
                        "✦ 近期暂无待办事项，点击右上角「+ 记事」快捷记录",
                        "✦ No pending tasks — tap '+ Note' above to add one",
                        "✦ 近期暫無待辦事項，點擊右上角「+ 記事」快捷記錄",
                    ),
                )
                views.setViewVisibility(R.id.widget_sch_note_2, View.GONE)
            } else if (lockEnabled) {
                views.setTextViewText(
                    R.id.widget_sch_note_1,
                    trLang(
                        lang,
                        "🔒 已开启密码锁 · 共有 ${upcomingNotes.size} 条待完成记事",
                        "🔒 App Lock active · ${upcomingNotes.size} pending note(s)",
                        "🔒 已開啟密碼鎖 · 共有 ${upcomingNotes.size} 條待完成記事",
                    ),
                )
                views.setViewVisibility(R.id.widget_sch_note_2, View.GONE)
            } else {
                val first = upcomingNotes[0]
                views.setTextViewText(R.id.widget_sch_note_1, formatScheduleLine(first, today, localZone))
                if (upcomingNotes.size >= 2) {
                    views.setTextViewText(R.id.widget_sch_note_2, formatScheduleLine(upcomingNotes[1], today, localZone))
                    views.setViewVisibility(R.id.widget_sch_note_2, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_sch_note_2, View.GONE)
                }
            }

            views.setOnClickPendingIntent(R.id.widget_sch_root, launchPendingIntent(context, 4021, ACTION_OPEN_TODAY))
            views.setOnClickPendingIntent(R.id.widget_sch_btn_note, launchPendingIntent(context, 4022, ACTION_QUICK_ADD_NOTE))
            views.setOnClickPendingIntent(R.id.widget_sch_btn_ledger, launchPendingIntent(context, 4023, ACTION_QUICK_ADD_LEDGER))
            return views
        }

        private fun formatScheduleLine(
            note: com.example.huangli.domain.model.CalendarNote,
            today: LocalDate,
            zone: ZoneId,
        ): String {
            val prefix = if (note.isPinned) "★" else "📌"
            val datePart = if (note.date == today) "" else " [${note.date.monthValue}/${note.date.dayOfMonth}]"
            val timePart = note.reminderAtEpochMillis?.let {
                val t = Instant.ofEpochMilli(it).atZone(zone).toLocalTime()
                " ${"%02d:%02d".format(t.hour, t.minute)}"
            }.orEmpty()
            return "$prefix$datePart$timePart ${note.title}"
        }

        private fun launchPendingIntent(context: Context, reqCode: Int, actionKey: String): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_WIDGET_ACTION, actionKey)
            }
            return PendingIntent.getActivity(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
