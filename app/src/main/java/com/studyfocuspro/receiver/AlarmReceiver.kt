package com.studyfocuspro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.MainActivity
import com.studyfocuspro.StudyFocusApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TRIGGER_ALARM = "com.studyfocuspro.ACTION_TRIGGER_ALARM"
        const val ACTION_PRE_REMINDER = "com.studyfocuspro.ACTION_PRE_REMINDER"
        const val ACTION_START_STUDY_FROM_ALARM = "com.studyfocuspro.ACTION_START_STUDY_FROM_ALARM"
        const val ACTION_SNOOZE_ALARM = "com.studyfocuspro.ACTION_SNOOZE_ALARM"
        const val ACTION_DISMISS_ALARM = "com.studyfocuspro.ACTION_DISMISS_ALARM"

        const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBJECT = "extra_subject"
        const val EXTRA_DURATION = "extra_duration"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_VIBRATE = "extra_vibrate"
        const val EXTRA_TARGET_PACKAGE = "extra_target_package"
        const val EXTRA_TARGET_APP_NAME = "extra_target_app_name"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val app = context.applicationContext as? StudyFocusApp ?: return
        val container = app.container

        val scheduleId = intent.getLongExtra(EXTRA_SCHEDULE_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Scheduled Study Session"
        val subject = intent.getStringExtra(EXTRA_SUBJECT) ?: "General Study"
        val duration = intent.getIntExtra(EXTRA_DURATION, 45)
        val soundId = intent.getStringExtra(EXTRA_SOUND_ID) ?: "CYBER_PULSE"
        val vibrate = intent.getBooleanExtra(EXTRA_VIBRATE, true)
        val targetPackage = intent.getStringExtra(EXTRA_TARGET_PACKAGE) ?: ""
        val targetAppName = intent.getStringExtra(EXTRA_TARGET_APP_NAME) ?: ""

        when (action) {
            ACTION_TRIGGER_ALARM -> {
                container.soundSynthesizer.triggerAlarmFeedback(soundId, vibrate)
                container.notificationHelper.showScheduledAlarmNotification(
                    scheduleId = scheduleId,
                    title = title,
                    subjectName = subject,
                    durationMinutes = duration,
                    targetAppPackage = targetPackage,
                    targetAppName = targetAppName
                )
                // Re-schedule next occurrence if repeating
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val entity = container.studyRepository.getScheduleById(scheduleId)
                        if (entity != null && (entity.isDailyRepeat || entity.repeatDaysCsv.isNotBlank())) {
                            container.alarmScheduler.scheduleOrUpdate(entity)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_PRE_REMINDER -> {
                val minsBefore = intent.getIntExtra(EXTRA_PRE_MINUTES, 10)
                if (vibrate) {
                    container.soundSynthesizer.vibrateDevice(longArrayOf(0, 180, 100, 180))
                }
                container.notificationHelper.showPreSessionReminderNotification(
                    scheduleId = scheduleId,
                    title = title,
                    subjectName = subject,
                    minutesBefore = minsBefore
                )
            }

            ACTION_START_STUDY_FROM_ALARM -> {
                container.notificationHelper.cancelNotification((1000 + scheduleId).toInt())
                // If user selected a target study application and tapped START STUDY notification action,
                // launch the target study app or open Study Focus Pro ActiveStudyScreen
                val launchedExternal = if (targetPackage.isNotBlank()) {
                    container.installedAppScanner.launchTargetApplication(targetPackage).isSuccess
                } else {
                    false
                }
                if (!launchedExternal) {
                    val mainIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra("launch_schedule_id", scheduleId)
                    }
                    runCatching { context.startActivity(mainIntent) }
                }
            }

            ACTION_SNOOZE_ALARM -> {
                container.notificationHelper.cancelNotification((1000 + scheduleId).toInt())
                container.alarmScheduler.scheduleSnooze(
                    scheduleId = scheduleId,
                    title = title,
                    subjectName = subject,
                    durationMinutes = duration,
                    targetPackage = targetPackage,
                    snoozeMinutes = 5
                )
            }

            ACTION_DISMISS_ALARM -> {
                container.notificationHelper.cancelNotification((1000 + scheduleId).toInt())
            }
        }
    }
}
