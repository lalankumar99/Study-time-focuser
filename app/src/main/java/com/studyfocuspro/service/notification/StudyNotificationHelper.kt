package com.studyfocuspro.service.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.studyfocuspro.receiver.AlarmReceiver
import com.studyfocuspro.utils.PermissionHelper

class StudyNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID_ALARM = "study_focus_alarm_channel"
        const val CHANNEL_ID_FOCUS = "study_focus_active_channel"
        const val NOTIFICATION_ID_FOCUS_SERVICE = 4100
        const val NOTIFICATION_ID_DISTRACTION_WARN = 4200
    }

    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    fun createNotificationChannels() {
        val alarmChannel = NotificationChannel(
            CHANNEL_ID_ALARM,
            context.getString(R.string.notification_channel_alarm_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_alarm_desc)
            enableVibration(true)
            setBypassDnd(false)
        }

        val focusChannel = NotificationChannel(
            CHANNEL_ID_FOCUS,
            context.getString(R.string.notification_channel_focus_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_focus_desc)
        }

        notificationManager.createNotificationChannel(alarmChannel)
        notificationManager.createNotificationChannel(focusChannel)
    }

    fun showScheduledAlarmNotification(
        scheduleId: Long,
        title: String,
        subjectName: String,
        durationMinutes: Int,
        targetAppPackage: String,
        targetAppName: String
    ) {
        if (!PermissionHelper.hasNotificationPermission(context)) return

        val startStudyIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_START_STUDY_FROM_ALARM
            putExtra(AlarmReceiver.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmReceiver.EXTRA_TITLE, title)
            putExtra(AlarmReceiver.EXTRA_SUBJECT, subjectName)
            putExtra(AlarmReceiver.EXTRA_DURATION, durationMinutes)
            putExtra(AlarmReceiver.EXTRA_TARGET_PACKAGE, targetAppPackage)
        }
        val startStudyPending = PendingIntent.getBroadcast(
            context,
            (scheduleId * 10 + 1).toInt(),
            startStudyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_SNOOZE_ALARM
            putExtra(AlarmReceiver.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmReceiver.EXTRA_TITLE, title)
            putExtra(AlarmReceiver.EXTRA_SUBJECT, subjectName)
            putExtra(AlarmReceiver.EXTRA_DURATION, durationMinutes)
            putExtra(AlarmReceiver.EXTRA_TARGET_PACKAGE, targetAppPackage)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            (scheduleId * 10 + 2).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("launch_schedule_id", scheduleId)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            scheduleId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.study_focus_icon)
        }.getOrNull()

        val targetInfo = if (targetAppName.isNotBlank()) " • Opens $targetAppName" else ""
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setLargeIcon(largeIconBitmap)
            .setContentTitle("Study Session Now: $title")
            .setContentText("$subjectName ($durationMinutes mins)$targetInfo")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .addAction(
                android.R.drawable.ic_media_play,
                "START STUDY",
                startStudyPending
            )
            .addAction(
                android.R.drawable.ic_popup_reminder,
                "SNOOZE 5M",
                snoozePending
            )
            .build()

        notificationManager.notify((1000 + scheduleId).toInt(), notification)
    }

    fun showPreSessionReminderNotification(
        scheduleId: Long,
        title: String,
        subjectName: String,
        minutesBefore: Int
    ) {
        if (!PermissionHelper.hasNotificationPermission(context)) return

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            (scheduleId + 5000).toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.study_focus_icon)
        }.getOrNull()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setLargeIcon(largeIconBitmap)
            .setContentTitle("Upcoming Study in $minutesBefore mins")
            .setContentText("$title ($subjectName) — Prepare your desk & materials.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        notificationManager.notify((2000 + scheduleId).toInt(), notification)
    }

    fun showDistractionWarningNotification(distractingAppName: String) {
        if (!PermissionHelper.hasNotificationPermission(context)) return

        val returnIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("return_to_focus", true)
        }
        val returnPending = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_DISTRACTION_WARN,
            returnIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.study_focus_icon)
        }.getOrNull()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ALARM)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setLargeIcon(largeIconBitmap)
            .setContentTitle("Strict Focus Guard Alert")
            .setContentText("You switched to $distractingAppName during an active study session. Tap to return to study.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(returnPending)
            .addAction(
                android.R.drawable.ic_menu_revert,
                "RETURN TO STUDY",
                returnPending
            )
            .build()

        notificationManager.notify(NOTIFICATION_ID_DISTRACTION_WARN, notification)
    }

    fun buildForegroundFocusNotification(
        sessionTitle: String,
        remainingFormatted: String,
        focusLevelLabel: String
    ): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_FOCUS_SERVICE,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.study_focus_icon)
        }.getOrNull()

        return NotificationCompat.Builder(context, CHANNEL_ID_FOCUS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setLargeIcon(largeIconBitmap)
            .setContentTitle("Focusing: $sessionTitle")
            .setContentText("$remainingFormatted remaining • $focusLevelLabel")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun cancelNotification(id: Int) {
        notificationManager.cancel(id)
    }
}
