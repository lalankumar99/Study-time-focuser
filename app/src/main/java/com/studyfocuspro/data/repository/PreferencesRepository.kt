package com.studyfocuspro.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.studyfocuspro.domain.model.AlarmSoundOption
import com.studyfocuspro.domain.model.AmbientMusicOption
import com.studyfocuspro.domain.model.UserPreferencesState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "study_focus_pro_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val DAILY_TARGET_MINUTES = intPreferencesKey("daily_target_minutes")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val DEFAULT_ALARM_SOUND = stringPreferencesKey("default_alarm_sound")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val BREAK_REMINDERS = booleanPreferencesKey("break_reminders")
        val PRE_SESSION_REMINDER = booleanPreferencesKey("pre_session_reminder")
        val SELECTED_FOCUS_LEVEL = intPreferencesKey("selected_focus_level")
        val APP_BLOCKER_ALWAYS_ON = booleanPreferencesKey("app_blocker_always_on")
        val STRICT_ACCESSIBILITY_CONSENT = booleanPreferencesKey("strict_accessibility_consent")
        val KIOSK_EXIT_PIN = stringPreferencesKey("kiosk_exit_pin")
        val ACTIVE_AMBIENT_MUSIC = stringPreferencesKey("active_ambient_music")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            studentName = prefs[Keys.STUDENT_NAME] ?: "Student",
            dailyTargetMinutes = prefs[Keys.DAILY_TARGET_MINUTES] ?: 120,
            darkModeMode = prefs[Keys.DARK_MODE] ?: "DARK",
            defaultAlarmSoundId = prefs[Keys.DEFAULT_ALARM_SOUND] ?: AlarmSoundOption.CYBER_PULSE.id,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            breakRemindersEnabled = prefs[Keys.BREAK_REMINDERS] ?: true,
            preSessionReminderEnabled = prefs[Keys.PRE_SESSION_REMINDER] ?: true,
            selectedFocusLevel = prefs[Keys.SELECTED_FOCUS_LEVEL] ?: 2,
            isAppBlockerAlwaysOn = prefs[Keys.APP_BLOCKER_ALWAYS_ON] ?: false,
            strictAccessibilityConsentGranted = prefs[Keys.STRICT_ACCESSIBILITY_CONSENT] ?: false,
            kioskExitPin = prefs[Keys.KIOSK_EXIT_PIN] ?: "2580",
            activeAmbientMusicId = prefs[Keys.ACTIVE_AMBIENT_MUSIC] ?: AmbientMusicOption.SILENT.id
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setStudentName(name: String) {
        context.dataStore.edit { it[Keys.STUDENT_NAME] = name.trim().ifEmpty { "Student" } }
    }

    suspend fun setDailyTargetMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_TARGET_MINUTES] = minutes.coerceIn(30, 720) }
    }

    suspend fun setDarkMode(mode: String) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }
    }

    suspend fun setDefaultAlarmSound(soundId: String) {
        context.dataStore.edit { it[Keys.DEFAULT_ALARM_SOUND] = soundId }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setBreakRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BREAK_REMINDERS] = enabled }
    }

    suspend fun setPreSessionReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRE_SESSION_REMINDER] = enabled }
    }

    suspend fun setSelectedFocusLevel(level: Int) {
        context.dataStore.edit { it[Keys.SELECTED_FOCUS_LEVEL] = level.coerceIn(1, 3) }
    }

    suspend fun setAppBlockerAlwaysOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_BLOCKER_ALWAYS_ON] = enabled }
    }

    suspend fun setStrictAccessibilityConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.STRICT_ACCESSIBILITY_CONSENT] = granted }
    }

    suspend fun setKioskExitPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            context.dataStore.edit { it[Keys.KIOSK_EXIT_PIN] = pin }
        }
    }

    suspend fun setActiveAmbientMusic(musicId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_AMBIENT_MUSIC] = musicId }
    }
}
