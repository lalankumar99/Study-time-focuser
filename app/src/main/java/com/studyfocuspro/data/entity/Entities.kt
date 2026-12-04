package com.studyfocuspro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: Long,
    val targetWeeklyMinutes: Int = 300,
    val iconName: String = "Book"
)

@Entity(tableName = "study_schedules")
data class StudyScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectId: Long,
    val subjectName: String,
    val subjectColorHex: Long,
    val dateEpochDay: Long, // LocalDate.toEpochDay()
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val durationMinutes: Int,
    val repeatDaysCsv: String = "", // e.g., "1,2,3,4,5" (ISO DayOfWeek 1=Mon..7=Sun), empty = once
    val isDailyRepeat: Boolean = false,
    val alarmSoundId: String = "CYBER_PULSE", // CYBER_PULSE, DEEP_CHIME, MORNING_BELL, SYSTEM_DEFAULT
    val vibrationEnabled: Boolean = true,
    val preReminderMinutes: Int = 10, // 0 = disabled, 5, 10, 15
    val targetAppPackage: String = "",
    val targetAppName: String = "",
    val focusLevel: Int = 1, // 1 = Normal, 2 = Strict, 3 = Kiosk
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduleId: Long? = null,
    val title: String,
    val subjectId: Long,
    val subjectName: String,
    val subjectColorHex: Long,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val plannedMinutes: Int,
    val actualMinutes: Int,
    val status: String, // "COMPLETED", "PARTIAL", "MISSED"
    val focusLevel: Int = 1,
    val focusPointsEarned: Int = 0,
    val sessionType: String = "FOCUS", // "FOCUS", "POMODORO", "SCHEDULED"
    val dateEpochDay: Long
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_countdowns")
data class ExamCountdownEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examTitle: String,
    val subjectName: String,
    val examTimestampMillis: Long,
    val targetReadinessPercent: Int = 85,
    val syllabusNotes: String = ""
)

@Entity(tableName = "monitored_apps")
data class MonitoredAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String, // "STUDY_TOOL", "DISTRACTING"
    val appTypeLabel: String = "Educational" // PDF Reader, Notes, E-book, Educational, Social/Game
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val badgeCategory: String, // "DAILY", "WEEKLY", "STREAK", "MILESTONE"
    val requiredPointsOrCount: Int,
    val currentProgress: Int,
    val isUnlocked: Boolean,
    val unlockedAtMillis: Long? = null
)
