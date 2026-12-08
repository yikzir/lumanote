package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.EntryType
import com.example.data.LumaDate
import com.example.data.ScheduleEntity
import java.util.Calendar
import java.util.Locale

data class DayOfTriggerPlan(
    val triggerAtMillis: Long,
    val isLeadReminder: Boolean,
    val isImmediateFallback: Boolean = false
)

object ReminderScheduler {
    private const val NIGHT_REQ_CODE = 4001
    private const val PREFS_NAME = "lumanote_alarm_ids"
    private const val KEY_ACTIVE_DAYOF_IDS = "active_dayof_ids"
    private const val KEY_FIRED_WINDOW_KEYS = "fired_window_keys"

    fun parseHourMinute(timeText: String): Pair<Int, Int>? {
        val trimmed = timeText.trim()
        if (trimmed.isBlank()) return null
        val upper = trimmed.uppercase(Locale.US)
        val isPm = upper.endsWith("PM")
        val isAm = upper.endsWith("AM")
        val clean = upper
            .removeSuffix("AM")
            .removeSuffix("PM")
            .trim()
        val parts = clean.split(":")
        val rawHour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
        if (minute !in 0..59) return null

        val hour24 = when {
            isAm -> {
                if (rawHour !in 1..12) return null
                if (rawHour == 12) 0 else rawHour
            }
            isPm -> {
                if (rawHour !in 1..12) return null
                if (rawHour == 12) 12 else rawHour + 12
            }
            else -> {
                if (rawHour !in 0..23) return null
                rawHour
            }
        }
        return hour24 to minute
    }

    fun computeScheduledTimestampMillis(dateIso: String, timeText: String): Long? {
        if (dateIso.isBlank()) return null
        val (hour, minute) = parseHourMinute(timeText) ?: return null
        val parts = dateIso.split("-")
        if (parts.size != 3) return null
        val itemDate = LumaDate.fromIso(dateIso)
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, itemDate.year)
            set(Calendar.MONTH, itemDate.month - 1)
            set(Calendar.DAY_OF_MONTH, itemDate.day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Properly subtracts lead time (e.g., scheduledTimestamp - 15 * 60_000L)
     * so advance alerts fire before the scheduled time, while supporting exact-time alerts
     * when leadMinutes == 0.
     */
    fun computeDayOfTrigger(
        scheduledTimestampMillis: Long,
        leadMinutes: Int,
        nowMillis: Long,
        alreadyFiredInsideLeadWindow: Boolean = false
    ): DayOfTriggerPlan? {
        if (scheduledTimestampMillis <= nowMillis) return null

        val safeLeadMinutes = leadMinutes.coerceAtLeast(0)
        if (safeLeadMinutes == 0) {
            return DayOfTriggerPlan(
                triggerAtMillis = scheduledTimestampMillis,
                isLeadReminder = false
            )
        }

        val leadMillis = safeLeadMinutes * 60_000L
        val leadTriggerMillis = scheduledTimestampMillis - leadMillis
        return if (leadTriggerMillis > nowMillis) {
            DayOfTriggerPlan(
                triggerAtMillis = leadTriggerMillis,
                isLeadReminder = true
            )
        } else if (!alreadyFiredInsideLeadWindow) {
            // User created or adjusted a schedule already within the lead window before the event:
            // deliver the advance alert promptly instead of delaying it until the event time itself.
            DayOfTriggerPlan(
                triggerAtMillis = nowMillis + 1_500L,
                isLeadReminder = true,
                isImmediateFallback = true
            )
        } else {
            null
        }
    }

    fun syncAlarms(
        context: Context,
        settings: AppSettings,
        allSchedules: List<ScheduleEntity>
    ) {
        ReminderReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowMillis = System.currentTimeMillis()
        val today = LumaDate.today()
        val tomorrowIso = today.plusDays(1).toIso()

        val tomorrowPlans = allSchedules
            .filter {
                it.dateIso == tomorrowIso &&
                    it.parsedEntryType() == EntryType.SCHEDULE &&
                    !it.isDone
            }
            .sortedBy { it.timeText }

        // 1. Night H-1 Reminder
        val customNightText = settings.nightReminderCustomText.trim()
        if (settings.nightReminderEnabled && (tomorrowPlans.isNotEmpty() || customNightText.isNotEmpty())) {
            val (hour, minute) = parseHourMinute(settings.nightReminderTime) ?: (21 to 0)

            val summary = tomorrowPlans
                .sortedByDescending { it.isPriority }
                .take(3)
                .joinToString(" · ") { item ->
                    val prefix = if (item.isPriority) "★ " else ""
                    "$prefix${item.timeText} ${item.title}"
                }

            val body = when {
                customNightText.isNotEmpty() && summary.isNotEmpty() -> "$customNightText\n$summary"
                customNightText.isNotEmpty() -> customNightText
                else -> summary
            }

            val title = if (settings.language == AppLanguage.ID) {
                "Besok · ${tomorrowPlans.size} Agenda"
            } else {
                "Tomorrow · ${tomorrowPlans.size} Agenda"
            }

            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, today.year)
                set(Calendar.MONTH, today.month - 1)
                set(Calendar.DAY_OF_MONTH, today.day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val pending = buildPendingIntent(context, NIGHT_REQ_CODE, title, body)
            scheduleExactOrIdle(alarmManager, cal.timeInMillis, pending)
        } else {
            cancelAlarm(context, alarmManager, NIGHT_REQ_CODE)
        }

        // 2. Day-Of Reminders for upcoming schedules (respecting real dateIso + leadMinutes)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val previousCodes = prefs.getStringSet(KEY_ACTIVE_DAYOF_IDS, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?: emptyList()
        previousCodes.forEach { code -> cancelAlarm(context, alarmManager, code) }

        val firedKeys = prefs.getStringSet(KEY_FIRED_WINDOW_KEYS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val newActiveCodes = mutableSetOf<String>()

        if (settings.dayOfReminderEnabled) {
            val upcomingSchedules = allSchedules
                .filter {
                    it.dateIso.isNotBlank() &&
                        it.parsedEntryType() == EntryType.SCHEDULE &&
                        !it.isDone &&
                        it.timeText.isNotBlank()
                }
                .sortedWith(compareBy<ScheduleEntity> { it.dateIso }.thenBy { it.timeText })

            val leadMinutes = settings.dayOfLeadMinutes.coerceAtLeast(0)

            upcomingSchedules.forEach { item ->
                val eventMillis = computeScheduledTimestampMillis(item.dateIso, item.timeText) ?: return@forEach
                val windowKey = "${item.id}_${eventMillis}_$leadMinutes"
                val plan = computeDayOfTrigger(
                    scheduledTimestampMillis = eventMillis,
                    leadMinutes = leadMinutes,
                    nowMillis = nowMillis,
                    alreadyFiredInsideLeadWindow = windowKey in firedKeys
                ) ?: return@forEach

                if (plan.isImmediateFallback) {
                    firedKeys.add(windowKey)
                }

                val title = if (plan.isLeadReminder) {
                    val leadLabel = when (leadMinutes) {
                        15 -> if (settings.language == AppLanguage.ID) "15 mnt lagi" else "In 15 min"
                        30 -> if (settings.language == AppLanguage.ID) "30 mnt lagi" else "In 30 min"
                        60 -> if (settings.language == AppLanguage.ID) "1 jam lagi" else "In 1 hr"
                        else -> if (settings.language == AppLanguage.ID) "$leadMinutes mnt lagi" else "In $leadMinutes min"
                    }
                    "$leadLabel · ${item.timeText}"
                } else {
                    if (settings.language == AppLanguage.ID) "Jadwal · ${item.timeText}" else "Schedule · ${item.timeText}"
                }

                val reqCode = 5000 + ((item.id and 0x3FFF).toInt())
                val pending = buildPendingIntent(context, reqCode, title, item.title)
                scheduleExactOrIdle(alarmManager, plan.triggerAtMillis, pending)
                newActiveCodes.add(reqCode.toString())
            }
        }

        prefs.edit()
            .putStringSet(KEY_ACTIVE_DAYOF_IDS, newActiveCodes)
            .putStringSet(KEY_FIRED_WINDOW_KEYS, firedKeys.take(200).toSet())
            .apply()
    }

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    private fun scheduleExactOrIdle(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        title: String,
        body: String
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_BODY, body)
            putExtra(ReminderReceiver.EXTRA_ID, requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
        }
    }
}
