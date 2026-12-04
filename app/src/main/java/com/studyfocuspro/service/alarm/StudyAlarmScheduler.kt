package com.studyfocuspro.service.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.receiver.AlarmReceiver
import com.studyfocuspro.utils.PermissionHelper
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class StudyAlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun scheduleOrUpdate(schedule: StudyScheduleEntity): Long? {
        if (!schedule.isEnabled) {
            cancelSchedule(schedule.id)
            return null
        }

        val triggerMillis = computeNextTriggerMillis(schedule) ?: return null
        val am = alarmManager ?: return null

        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(AlarmReceiver.EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(AlarmReceiver.EXTRA_TITLE, schedule.title)
            putExtra(AlarmReceiver.EXTRA_SUBJECT, schedule.subjectName)
            putExtra(AlarmReceiver.EXTRA_DURATION, schedule.durationMinutes)
            putExtra(AlarmReceiver.EXTRA_SOUND_ID, schedule.alarmSoundId)
            putExtra(AlarmReceiver.EXTRA_VIBRATE, schedule.vibrationEnabled)
            putExtra(AlarmReceiver.EXTRA_TARGET_PACKAGE, schedule.targetAppPackage)
            putExtra(AlarmReceiver.EXTRA_TARGET_APP_NAME, schedule.targetAppName)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            schedule.id.toInt(),
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrWindow(am, triggerMillis, pendingIntent)

        // Schedule pre-session reminder if enabled and still in the future
        if (schedule.preReminderMinutes > 0) {
            val preMillis = triggerMillis - schedule.preReminderMinutes * 60_000L
            if (preMillis > System.currentTimeMillis() + 5_000L) {
                val preIntent = Intent(context, AlarmReceiver::class.java).apply {
                    action = AlarmReceiver.ACTION_PRE_REMINDER
                    putExtra(AlarmReceiver.EXTRA_SCHEDULE_ID, schedule.id)
                    putExtra(AlarmReceiver.EXTRA_TITLE, schedule.title)
                    putExtra(AlarmReceiver.EXTRA_SUBJECT, schedule.subjectName)
                    putExtra(AlarmReceiver.EXTRA_PRE_MINUTES, schedule.preReminderMinutes)
                }
                val prePending = PendingIntent.getBroadcast(
                    context,
                    (schedule.id + 50_000L).toInt(),
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleExactOrWindow(am, preMillis, prePending)
            }
        }

        return triggerMillis
    }

    fun scheduleSnooze(
        scheduleId: Long,
        title: String,
        subjectName: String,
        durationMinutes: Int,
        targetPackage: String,
        snoozeMinutes: Int = 5
    ) {
        val am = alarmManager ?: return
        val triggerMillis = System.currentTimeMillis() + snoozeMinutes * 60_000L
        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(AlarmReceiver.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmReceiver.EXTRA_TITLE, title)
            putExtra(AlarmReceiver.EXTRA_SUBJECT, subjectName)
            putExtra(AlarmReceiver.EXTRA_DURATION, durationMinutes)
            putExtra(AlarmReceiver.EXTRA_TARGET_PACKAGE, targetPackage)
            putExtra(AlarmReceiver.EXTRA_VIBRATE, true)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (scheduleId + 90_000L).toInt(),
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrWindow(am, triggerMillis, pendingIntent)
    }

    fun cancelSchedule(scheduleId: Long) {
        val am = alarmManager ?: return
        val mainIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
        }
        val mainPending = PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(),
            mainIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (mainPending != null) {
            am.cancel(mainPending)
            mainPending.cancel()
        }

        val preIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_PRE_REMINDER
        }
        val prePending = PendingIntent.getBroadcast(
            context,
            (scheduleId + 50_000L).toInt(),
            preIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (prePending != null) {
            am.cancel(prePending)
            prePending.cancel()
        }
    }

    private fun scheduleExactOrWindow(
        am: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        runCatching {
            if (PermissionHelper.canScheduleExactAlarms(context)) {
                am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                // Graceful fallback when exact alarm permission is denied
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    fun computeNextTriggerMillis(
        schedule: StudyScheduleEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val zone = ZoneId.systemDefault()
        val nowDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zone)
        val startTime = LocalTime.of(
            schedule.startHour.coerceIn(0, 23),
            schedule.startMinute.coerceIn(0, 59)
        )

        if (schedule.isDailyRepeat) {
            var candidate = LocalDateTime.of(nowDateTime.toLocalDate(), startTime)
            if (!candidate.isAfter(nowDateTime)) {
                candidate = candidate.plusDays(1)
            }
            return candidate.atZone(zone).toInstant().toEpochMilli()
        }

        val repeatDays = schedule.repeatDaysCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()

        if (repeatDays.isNotEmpty()) {
            for (offset in 0..7) {
                val date = nowDateTime.toLocalDate().plusDays(offset.toLong())
                if (repeatDays.contains(date.dayOfWeek.value)) {
                    val candidate = LocalDateTime.of(date, startTime)
                    if (candidate.isAfter(nowDateTime)) {
                        return candidate.atZone(zone).toInstant().toEpochMilli()
                    }
                }
            }
            return null
        }

        // Single-date schedule
        val scheduledDate = LocalDate.ofEpochDay(schedule.dateEpochDay)
        val candidate = LocalDateTime.of(scheduledDate, startTime)
        return if (candidate.isAfter(nowDateTime)) {
            candidate.atZone(zone).toInstant().toEpochMilli()
        } else {
            // If set for today and time passed, roll to tomorrow if still enabled
            LocalDateTime.of(nowDateTime.toLocalDate().plusDays(1), startTime)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()
        }
    }
}
