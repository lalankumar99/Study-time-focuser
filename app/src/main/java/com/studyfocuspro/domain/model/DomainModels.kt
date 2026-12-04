package com.studyfocuspro.domain.model

import android.graphics.drawable.Drawable

enum class FocusLevel(val level: Int, val title: String, val subtitle: String) {
    NORMAL(
        1,
        "Basic Timer",
        "Study timer and alarms only. No apps are blocked."
    ),
    STRICT(
        2,
        "App Blocker",
        "Blocks distracting apps you pick and returns you to your study screen."
    ),
    KIOSK(
        3,
        "Study Lock",
        "Pins the screen to study apps on dedicated tablets with a PIN exit."
    );

    companion object {
        fun fromInt(value: Int): FocusLevel = entries.firstOrNull { it.level == value } ?: STRICT
    }
}

enum class AlarmSoundOption(val id: String, val label: String, val freqHz: Double) {
    CYBER_PULSE("CYBER_PULSE", "Bright Pulse", 660.0),
    DEEP_CHIME("DEEP_CHIME", "Calm Bell", 528.0),
    MORNING_BELL("MORNING_BELL", "Morning Chime", 880.0),
    SYSTEM_DEFAULT("SYSTEM_DEFAULT", "Phone Default Alarm", 440.0);

    companion object {
        fun fromId(id: String): AlarmSoundOption = entries.firstOrNull { it.id == id } ?: CYBER_PULSE
    }
}

enum class AmbientMusicOption(val id: String, val title: String, val subtitle: String, val baseHz: Double) {
    ALPHA_WAVES("ALPHA_WAVES", "Focus Waves", "Calm tone for reading", 220.0),
    WARM_LOFI_PAD("WARM_LOFI_PAD", "Soft Synth", "Gentle ambient sound", 174.61),
    PINK_RAIN("PINK_RAIN", "Rain Sound", "Soft rain background", 130.81),
    SILENT("SILENT", "Silent", "No background sound", 0.0)
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val categoryTag: String,
    val isSelectedAsStudyApp: Boolean = false,
    val isSelectedAsDistractingApp: Boolean = false,
    val icon: Drawable? = null
)

data class DailyStudyPoint(
    val dayLabel: String,
    val dateEpochDay: Long,
    val minutesStudied: Int,
    val targetMinutes: Int
)

data class SubjectBreakdown(
    val subjectName: String,
    val colorHex: Long,
    val minutes: Int,
    val percentage: Float
)

data class AnalyticsSummary(
    val todayMinutes: Int,
    val weeklyMinutes: Int,
    val monthlyMinutes: Int,
    val dailyTargetMinutes: Int,
    val completedSessionsCount: Int,
    val missedSessionsCount: Int,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val totalFocusPoints: Int,
    val weeklyChart: List<DailyStudyPoint>,
    val subjectBreakdowns: List<SubjectBreakdown>
)

data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val studentName: String = "Student",
    val dailyTargetMinutes: Int = 120,
    val darkModeMode: String = "DARK",
    val defaultAlarmSoundId: String = AlarmSoundOption.CYBER_PULSE.id,
    val vibrationEnabled: Boolean = true,
    val breakRemindersEnabled: Boolean = true,
    val preSessionReminderEnabled: Boolean = true,
    val selectedFocusLevel: Int = 2,
    val isAppBlockerAlwaysOn: Boolean = false,
    val strictAccessibilityConsentGranted: Boolean = false,
    val kioskExitPin: String = "2580",
    val activeAmbientMusicId: String = AmbientMusicOption.SILENT.id
)
