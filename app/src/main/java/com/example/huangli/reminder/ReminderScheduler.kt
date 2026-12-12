package com.example.huangli.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.huangli.MainActivity
import com.example.huangli.data.AppContainer
import com.example.huangli.domain.model.CalendarNote
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

object ReminderScheduler {

    fun areNotificationsEnabled(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        return am.canScheduleExactAlarms()
    }

    fun openNotificationSettings(context: Context) {
        val candidates = listOf(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            },
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            },
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val exactIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(exactIntent) }.isSuccess) return
        }
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }

    fun schedule(context: Context, hour: Int, minute: Int) {
        val triggerAt = nextDailyTriggerMillis(hour, minute)
        scheduleExactWakeup(context, triggerAt, dailyAlmanacPendingIntent(context))
    }

    fun scheduleDirectionWealth(context: Context, hour: Int, minute: Int) {
        val triggerAt = nextDailyTriggerMillis(hour, minute)
        scheduleExactWakeup(context, triggerAt, directionWealthPendingIntent(context))
    }

    fun scheduleCalendarNote(context: Context, note: CalendarNote) {
        if (note.isCompleted) {
            cancelCalendarNote(context, note)
            return
        }
        val triggerAt = note.reminderAtEpochMillis ?: return
        if (triggerAt <= System.currentTimeMillis()) return
        scheduleExactWakeup(context, triggerAt, calendarNotePendingIntent(context, note))
    }

    fun scheduleCalendarNotes(context: Context, notes: List<CalendarNote>) {
        notes.forEach { scheduleCalendarNote(context, it) }
    }

    fun cancelCalendarNote(context: Context, note: CalendarNote) {
        context.getSystemService(AlarmManager::class.java)?.cancel(calendarNotePendingIntent(context, note))
    }

    fun cancelCalendarNotes(context: Context, notes: List<CalendarNote>) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        notes.forEach { am.cancel(calendarNotePendingIntent(context, it)) }
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(dailyAlmanacPendingIntent(context))
    }

    fun cancelDirectionWealth(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(directionWealthPendingIntent(context))
    }

    fun syncAll(context: Context) {
        val appContext = context.applicationContext
        val state = AppContainer.personalizationRepository(appContext).state.value
        if (state.dailyReminderEnabled) {
            schedule(appContext, state.reminderHour, state.reminderMinute)
        } else {
            cancel(appContext)
        }
        if (state.directionWealthReminderEnabled && state.directionWealthBazi != null) {
            scheduleDirectionWealth(appContext, state.directionWealthReminderHour, state.directionWealthReminderMinute)
        } else {
            cancelDirectionWealth(appContext)
        }
        val now = System.currentTimeMillis()
        AppContainer.dailyRecordsRepository(appContext).state.value.notes
            .filter { !it.isCompleted && (it.reminderAtEpochMillis ?: 0L) > now }
            .forEach { scheduleCalendarNote(appContext, it) }
    }

    fun sendImmediateTestReminder(context: Context): Boolean {
        if (!areNotificationsEnabled(context)) return false
        ReminderReceiver.postTestNotification(context.applicationContext)
        return true
    }

    internal fun nextDailyTriggerMillis(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val nowZdt = java.time.Instant.ofEpochMilli(nowMillis).atZone(zone)
        var candidate = ZonedDateTime.of(
            nowZdt.toLocalDate(),
            LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59), 0, 0),
            zone,
        )
        if (candidate.toInstant().toEpochMilli() <= nowMillis) {
            candidate = candidate.plusDays(1)
        }
        return candidate.toInstant().toEpochMilli()
    }

    internal fun computeNoteReminderMillis(
        date: LocalDate,
        hour: Int,
        minute: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long = ZonedDateTime.of(
        date,
        LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59), 0, 0),
        zone,
    ).toInstant().toEpochMilli()

    private fun scheduleExactWakeup(
        context: Context,
        triggerAtMillis: Long,
        operation: PendingIntent,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        if (canScheduleExactAlarms(context)) {
            val scheduledClock = runCatching {
                val showIntent = showAppPendingIntent(context)
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                    operation,
                )
            }.isSuccess
            if (scheduledClock) return

            val scheduledExact = runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    operation,
                )
            }.isSuccess
            if (scheduledExact) return
        }
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                operation,
            )
        }
    }

    private fun showAppPendingIntent(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        1001,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun dailyAlmanacPendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION_DAILY_ALMANAC)
            .putExtra(EXTRA_REMINDER_TYPE, TYPE_DAILY_ALMANAC),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun directionWealthPendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        DIRECTION_WEALTH_REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION_DIRECTION_WEALTH)
            .putExtra(EXTRA_REMINDER_TYPE, TYPE_DIRECTION_WEALTH),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun calendarNotePendingIntent(context: Context, note: CalendarNote): PendingIntent = PendingIntent.getBroadcast(
        context,
        note.id.hashCode() and Int.MAX_VALUE,
        Intent(context, ReminderReceiver::class.java)
            .setAction("com.example.huangli.reminder.NOTE_${note.id}")
            .putExtra(EXTRA_REMINDER_TYPE, TYPE_CALENDAR_NOTE)
            .putExtra(EXTRA_NOTE_ID, note.id)
            .putExtra(EXTRA_NOTE_TITLE, note.title)
            .putExtra(EXTRA_NOTE_CONTENT, note.content)
            .putExtra(EXTRA_NOTE_TAG, note.tag),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private const val REQUEST_CODE = 1008
    private const val DIRECTION_WEALTH_REQUEST_CODE = 1009
    private const val ACTION_DAILY_ALMANAC = "com.example.huangli.reminder.DAILY_ALMANAC"
    private const val ACTION_DIRECTION_WEALTH = "com.example.huangli.reminder.DIRECTION_WEALTH"
    const val EXTRA_REMINDER_TYPE = "reminder_type"
    const val TYPE_DAILY_ALMANAC = "daily_almanac"
    const val TYPE_DIRECTION_WEALTH = "direction_wealth"
    const val TYPE_CALENDAR_NOTE = "calendar_note"
    const val EXTRA_NOTE_ID = "note_id"
    const val EXTRA_NOTE_TITLE = "note_title"
    const val EXTRA_NOTE_CONTENT = "note_content"
    const val EXTRA_NOTE_TAG = "note_tag"
}
