package com.example.huangli.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.huangli.MainActivity
import com.example.huangli.data.AppContainer
import com.example.huangli.data.real.DirectionWealthRule
import com.example.huangli.data.real.TraditionalPersonalRuleEngine
import com.example.huangli.data.real.TymeCalendarCalculator
import com.example.huangli.data.real.TymeYijiRuleEngine
import com.example.huangli.domain.model.BaziRequest
import com.example.huangli.domain.model.YijiVerdict
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.localizedText
import com.example.huangli.ui.i18n.resolveAuto
import com.example.huangli.ui.i18n.trLang
import java.time.LocalDate
import java.time.ZoneId

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val type = intent?.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TYPE)

        // Always re-arm next day's exact alarm first so daily schedules never break
        val state = AppContainer.personalizationRepository(appContext).state.value
        when (type) {
            ReminderScheduler.TYPE_DIRECTION_WEALTH -> {
                if (state.directionWealthReminderEnabled && state.directionWealthBazi != null) {
                    ReminderScheduler.scheduleDirectionWealth(
                        appContext,
                        state.directionWealthReminderHour,
                        state.directionWealthReminderMinute,
                    )
                }
            }
            ReminderScheduler.TYPE_CALENDAR_NOTE -> Unit
            else -> {
                if (state.dailyReminderEnabled) {
                    ReminderScheduler.schedule(appContext, state.reminderHour, state.reminderMinute)
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        when (type) {
            ReminderScheduler.TYPE_DIRECTION_WEALTH -> postDirectionWealthIfMatched(appContext)
            ReminderScheduler.TYPE_CALENDAR_NOTE -> if (intent != null) postCalendarNote(appContext, intent)
            else -> postDailyAlmanac(appContext)
        }
    }

    private fun postCalendarNote(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_ID).orEmpty()
        // Skip if note was deleted or already marked completed before trigger time
        if (noteId.isNotBlank()) {
            val currentNote = AppContainer.dailyRecordsRepository(context).state.value.notes.firstOrNull { it.id == noteId }
            if (currentNote != null && currentNote.isCompleted) return
        }

        val lang = AppContainer.personalizationRepository(context).state.value.language.resolveAuto()
        val rawTitle = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_TITLE).orEmpty()
        val title = if (rawTitle.isBlank()) AppLocalization.localize("日历记事提醒", lang) else rawTitle
        val content = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_CONTENT).orEmpty()
        val rawTag = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_TAG).orEmpty().ifBlank { "日常" }
        val tag = AppLocalization.localize(rawTag, lang)
        val text = listOf("[$tag]", content).filter { it.isNotBlank() }.joinToString(" ")
        val id = (if (noteId.isNotBlank()) noteId.hashCode() else System.currentTimeMillis().toInt()) and Int.MAX_VALUE
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureHighChannel(manager, NOTE_CHANNEL_ID, AppLocalization.localize("日历记事提醒", lang))
        manager.notify(
            id,
            NotificationCompat.Builder(context, NOTE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(openAppIntent(context, id))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build(),
        )
    }

    private fun postDailyAlmanac(context: Context) {
        val state = AppContainer.personalizationRepository(context).state.value
        if (!state.dailyReminderEnabled) return
        val lang = state.language.resolveAuto()
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureHighChannel(manager, ALMANAC_CHANNEL_ID, AppLocalization.localize("每日黄历提醒", lang))

        val todayFacts = runCatching { TymeCalendarCalculator().calculate(LocalDate.now(CHINA_ZONE)) }.getOrNull()
        val fourStrike = state.personalBazi?.let { saved ->
            runCatching {
                if (todayFacts == null) null else TraditionalPersonalRuleEngine.fourStrike(
                    TraditionalPersonalRuleEngine.birthYearBranch(saved),
                    todayFacts.ganzhi.year.takeLast(1),
                    todayFacts.ganzhi.day.takeLast(1),
                )
            }.getOrNull()
        }

        val reminderText = if (fourStrike != null) {
            AppLocalization.localize("${fourStrike.title}：重大出行、搬家、签约或诉讼等宜谨慎另择时间。", lang)
        } else if (todayFacts != null) {
            val yiji = runCatching { TymeYijiRuleEngine().evaluate(todayFacts) }.getOrNull()
            val yi = yiji?.decisions?.filter { it.verdict == YijiVerdict.SUITABLE }?.take(4)
                ?.joinToString(if (lang == com.example.huangli.ui.i18n.ResolvedLanguage.EN) ", " else "、") {
                    AppLocalization.localize(it.displayName, lang)
                }.orEmpty()
            val lunar = todayFacts.lunarDate.localizedText(lang)
            if (yi.isNotBlank()) {
                trLang(lang, "$lunar · 宜：$yi", "$lunar · Good for: $yi", "$lunar · 宜：$yi")
            } else {
                AppLocalization.localize("查看今日宜忌、吉时与日柱。", lang)
            }
        } else {
            AppLocalization.localize("查看今日宜忌、吉时与日柱。", lang)
        }

        val titleText = AppLocalization.localize(if (fourStrike == null) "今日黄历已更新" else "今日个人四击提醒", lang)
        val notification = NotificationCompat.Builder(context, ALMANAC_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(titleText)
            .setContentText(reminderText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminderText))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(openAppIntent(context, ALMANAC_NOTIFICATION_ID))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(ALMANAC_NOTIFICATION_ID, notification)
    }

    private fun postDirectionWealthIfMatched(context: Context) {
        val state = AppContainer.personalizationRepository(context).state.value
        if (!state.directionWealthReminderEnabled) return
        val saved = state.directionWealthBazi ?: return
        val advice = runCatching {
            val request = BaziRequest(
                birthDate = LocalDate.parse(saved.birthDate),
                birthHour = saved.birthHour,
                birthMinute = saved.birthMinute,
                gender = saved.gender,
            )
            val chart = AppContainer.baziCalculator.calculate(request)
            val today = LocalDate.now(CHINA_ZONE)
            val todayPillar = TymeCalendarCalculator().calculate(today).ganzhi.day
            DirectionWealthRule.evaluate(
                dayMaster = chart.dayMaster,
                strength = chart.dayMasterProfile.strength.level,
                dayPillar = todayPillar,
            )
        }.getOrNull() ?: return
        if (!advice.isRecommendedDay) return

        val lang = state.language.resolveAuto()
        val locTitle = AppLocalization.localize(advice.title, lang)
        val locMsg = AppLocalization.localize(advice.message, lang)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureHighChannel(manager, DIRECTION_CHANNEL_ID, AppLocalization.localize("方向旺财提醒", lang))
        val notification = NotificationCompat.Builder(context, DIRECTION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(locTitle)
            .setContentText(locMsg)
            .setStyle(NotificationCompat.BigTextStyle().bigText(locMsg))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(openAppIntent(context, DIRECTION_NOTIFICATION_ID))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(DIRECTION_NOTIFICATION_ID, notification)
    }

    companion object {
        private val CHINA_ZONE: ZoneId = ZoneId.of("Asia/Shanghai")
        private const val ALMANAC_CHANNEL_ID = "daily_almanac_high_v2"
        private const val DIRECTION_CHANNEL_ID = "direction_wealth_high_v2"
        private const val NOTE_CHANNEL_ID = "calendar_notes_high_v2"
        private const val ALMANAC_NOTIFICATION_ID = 1008
        private const val DIRECTION_NOTIFICATION_ID = 1009
        private const val TEST_NOTIFICATION_ID = 1099

        internal fun postTestNotification(context: Context) {
            val lang = AppContainer.personalizationRepository(context).state.value.language.resolveAuto()
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            ensureHighChannel(manager, NOTE_CHANNEL_ID, AppLocalization.localize("日历记事提醒", lang))
            val title = trLang(lang, "提醒功能测试成功", "Reminder Test Successful", "提醒功能測試成功")
            val body = trLang(
                lang,
                "通知横幅与铃声正常，日历记事与每日黄历提醒将在设定时间准时推送。",
                "Banner and sound are active. Calendar note and daily almanac alerts will fire on time.",
                "通知橫幅與鈴聲正常，日曆記事與每日黃曆提醒將在設定時間準時推送。",
            )
            val notification = NotificationCompat.Builder(context, NOTE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(openAppStaticIntent(context, TEST_NOTIFICATION_ID))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            manager.notify(TEST_NOTIFICATION_ID, notification)
        }

        private fun ensureHighChannel(manager: NotificationManager, id: String, name: String) {
            val channel = NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
                enableVibration(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }

        private fun openAppStaticIntent(context: Context, requestCode: Int) = PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun openAppIntent(context: Context, requestCode: Int) = openAppStaticIntent(context, requestCode)
}
