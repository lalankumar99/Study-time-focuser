package com.studyfocuspro.service.focus

import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.studyfocuspro.StudyFocusApp
import com.studyfocuspro.service.notification.StudyNotificationHelper
import com.studyfocuspro.utils.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveFocusState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val sessionTitle: String = "Deep Study Session",
    val subjectId: Long = 1L,
    val subjectName: String = "Algorithms & Data Structures",
    val subjectColorHex: Long = 0xFF00E5FF,
    val totalSeconds: Int = 1500,
    val remainingSeconds: Int = 1500,
    val focusLevel: Int = 1,
    val targetAppPackage: String = "",
    val targetAppName: String = "",
    val lastDetectedDistractingApp: String? = null,
    val distractionWarningCount: Int = 0
)

class FocusMonitorService : Service() {

    companion object {
        const val ACTION_START_FOCUS = "com.studyfocuspro.ACTION_START_FOCUS"
        const val ACTION_PAUSE_FOCUS = "com.studyfocuspro.ACTION_PAUSE_FOCUS"
        const val ACTION_RESUME_FOCUS = "com.studyfocuspro.ACTION_RESUME_FOCUS"
        const val ACTION_STOP_FOCUS = "com.studyfocuspro.ACTION_STOP_FOCUS"
        const val ACTION_CLEAR_WARNING = "com.studyfocuspro.ACTION_CLEAR_WARNING"

        private val _focusState = MutableStateFlow(ActiveFocusState())
        val focusState: StateFlow<ActiveFocusState> = _focusState.asStateFlow()

        fun notifyDistractionFromAccessibility(appName: String, context: Context) {
            val current = _focusState.value
            if (!current.isRunning || current.isPaused || current.focusLevel < 2) return
            _focusState.value = current.copy(
                lastDetectedDistractingApp = appName,
                distractionWarningCount = current.distractionWarningCount + 1
            )
            val app = context.applicationContext as? StudyFocusApp
            app?.container?.notificationHelper?.showDistractionWarningNotification(appName)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY
        when (action) {
            ACTION_START_FOCUS -> {
                val title = intent.getStringExtra("title") ?: "Focused Study Session"
                val subjectId = intent.getLongExtra("subjectId", 1L)
                val subjectName = intent.getStringExtra("subjectName") ?: "General Study"
                val subjectColor = intent.getLongExtra("subjectColorHex", 0xFF00E5FF)
                val durationMinutes = intent.getIntExtra("durationMinutes", 25).coerceAtLeast(1)
                val focusLevel = intent.getIntExtra("focusLevel", 1)
                val targetPkg = intent.getStringExtra("targetAppPackage") ?: ""
                val targetName = intent.getStringExtra("targetAppName") ?: ""
                startFocusSession(
                    title = title,
                    subjectId = subjectId,
                    subjectName = subjectName,
                    subjectColorHex = subjectColor,
                    durationSeconds = durationMinutes * 60,
                    focusLevel = focusLevel,
                    targetAppPackage = targetPkg,
                    targetAppName = targetName
                )
            }
            ACTION_PAUSE_FOCUS -> {
                _focusState.value = _focusState.value.copy(isPaused = true)
            }
            ACTION_RESUME_FOCUS -> {
                _focusState.value = _focusState.value.copy(isPaused = false)
            }
            ACTION_CLEAR_WARNING -> {
                _focusState.value = _focusState.value.copy(lastDetectedDistractingApp = null)
            }
            ACTION_STOP_FOCUS -> {
                stopFocusSession()
            }
        }
        return START_NOT_STICKY
    }

    private fun startFocusSession(
        title: String,
        subjectId: Long,
        subjectName: String,
        subjectColorHex: Long,
        durationSeconds: Int,
        focusLevel: Int,
        targetAppPackage: String,
        targetAppName: String
    ) {
        val app = applicationContext as? StudyFocusApp ?: return
        val levelLabel = when (focusLevel) {
            2 -> "Level 2 Strict Guard"
            3 -> "Level 3 Kiosk Mode"
            else -> "Level 1 Normal Focus"
        }

        _focusState.value = ActiveFocusState(
            isRunning = true,
            isPaused = false,
            sessionTitle = title,
            subjectId = subjectId,
            subjectName = subjectName,
            subjectColorHex = subjectColorHex,
            totalSeconds = durationSeconds,
            remainingSeconds = durationSeconds,
            focusLevel = focusLevel,
            targetAppPackage = targetAppPackage,
            targetAppName = targetAppName
        )

        val notification = app.container.notificationHelper.buildForegroundFocusNotification(
            sessionTitle = title,
            remainingFormatted = formatTime(durationSeconds),
            focusLevelLabel = levelLabel
        )

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    StudyNotificationHelper.NOTIFICATION_ID_FOCUS_SERVICE,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(StudyNotificationHelper.NOTIFICATION_ID_FOCUS_SERVICE, notification)
            }
        }

        timerJob?.cancel()
        timerJob = serviceScope.launch {
            var tickCounter = 0
            while (isActive && _focusState.value.remainingSeconds > 0) {
                delay(1000L)
                val current = _focusState.value
                if (!current.isRunning) break
                if (!current.isPaused) {
                    val nextRem = (current.remainingSeconds - 1).coerceAtLeast(0)
                    _focusState.value = current.copy(remainingSeconds = nextRem)

                    tickCounter++
                    if (tickCounter % 5 == 0) {
                        val updatedNotif = app.container.notificationHelper.buildForegroundFocusNotification(
                            sessionTitle = current.sessionTitle,
                            remainingFormatted = formatTime(nextRem),
                            focusLevelLabel = levelLabel
                        )
                        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                        if (PermissionHelper.hasNotificationPermission(this@FocusMonitorService)) {
                            nm.notify(StudyNotificationHelper.NOTIFICATION_ID_FOCUS_SERVICE, updatedNotif)
                        }
                    }

                    // In Level 2 Strict Focus, if Usage Stats is granted, check foreground app every 4 seconds
                    if (current.focusLevel >= 2 && tickCounter % 4 == 0 && PermissionHelper.hasUsageStatsPermission(this@FocusMonitorService)) {
                        checkForegroundUsageStats(app)
                    }
                }
            }
            if (_focusState.value.remainingSeconds == 0 && _focusState.value.isRunning) {
                app.container.soundSynthesizer.playSessionCompleteChime(vibrate = true)
            }
        }
    }

    private suspend fun checkForegroundUsageStats(app: StudyFocusApp) {
        val distractingApps = app.container.studyRepository.getMonitoredAppsByCategory("DISTRACTING")
        if (distractingApps.isEmpty()) return
        val distractingMap = distractingApps.associateBy { it.packageName }

        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return
        val end = System.currentTimeMillis()
        val start = end - 8_000L
        val events = usm.queryEvents(start, end)
        val event = UsageEvents.Event()
        var latestForegroundPkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                latestForegroundPkg = event.packageName
            }
        }
        val matched = latestForegroundPkg?.let { distractingMap[it] }
        if (matched != null) {
            val current = _focusState.value
            _focusState.value = current.copy(
                lastDetectedDistractingApp = matched.appName,
                distractionWarningCount = current.distractionWarningCount + 1
            )
            app.container.notificationHelper.showDistractionWarningNotification(matched.appName)
        }
    }

    private fun stopFocusSession() {
        timerJob?.cancel()
        timerJob = null
        _focusState.value = ActiveFocusState(isRunning = false)
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%02d:%02d", m, s)
    }

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }
}
