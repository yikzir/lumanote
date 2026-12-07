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

object ReminderScheduler {
    private const val NIGHT_REQ_CODE = 4001
    private const val PREFS_NAME = "lumanote_alarm_ids"
    private const val KEY_ACTIVE_DAYOF_IDS = "active_dayof_ids"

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
            val parts = settings.nightReminderTime.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 21
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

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

        val newActiveCodes = mutableSetOf<String>()
        if (settings.dayOfReminderEnabled) {
            val upcomingSchedules = allSchedules
                .filter {
                    it.parsedEntryType() == EntryType.SCHEDULE &&
                        !it.isDone &&
                        it.timeText.isNotBlank()
                }
                .sortedWith(compareBy<ScheduleEntity> { it.dateIso }.thenBy { it.timeText })

            val leadMinutes = settings.dayOfLeadMinutes.coerceAtLeast(0)
            val leadMillis = leadMinutes * 60_000L

            upcomingSchedules.forEach { item ->
                val parts = item.timeText.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: return@forEach
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                val itemDate = LumaDate.fromIso(item.dateIso)

                val eventCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, itemDate.year)
                    set(Calendar.MONTH, itemDate.month - 1)
                    set(Calendar.DAY_OF_MONTH, itemDate.day)
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val eventMillis = eventCal.timeInMillis
                if (eventMillis <= nowMillis) return@forEach

                val leadTriggerMillis = eventMillis - leadMillis
                val triggerMillis = if (leadTriggerMillis > nowMillis) leadTriggerMillis else eventMillis
                val usingLead = leadTriggerMillis > nowMillis && leadMinutes > 0

                val title = if (usingLead) {
                    val leadLabel = when (leadMinutes) {
                        15 -> if (settings.language == AppLanguage.ID) "15 mnt lagi" else "In 15 min"
                        30 -> if (settings.language == AppLanguage.ID) "30 mnt lagi" else "In 30 min"
                        else -> if (settings.language == AppLanguage.ID) "1 jam lagi" else "In 1 hr"
                    }
                    "$leadLabel · ${item.timeText}"
                } else {
                    if (settings.language == AppLanguage.ID) "Jadwal · ${item.timeText}" else "Schedule · ${item.timeText}"
                }

                val reqCode = 5000 + ((item.id and 0x3FFF).toInt())
                val pending = buildPendingIntent(context, reqCode, title, item.title)
                scheduleExactOrIdle(alarmManager, triggerMillis, pending)
                newActiveCodes.add(reqCode.toString())
            }
        }
        prefs.edit().putStringSet(KEY_ACTIVE_DAYOF_IDS, newActiveCodes).apply()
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
