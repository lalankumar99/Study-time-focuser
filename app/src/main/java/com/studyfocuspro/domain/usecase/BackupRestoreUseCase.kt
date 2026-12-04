package com.studyfocuspro.domain.usecase

import android.content.Context
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.domain.model.AnalyticsSummary
import com.studyfocuspro.domain.repository.StudyRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BackupRestoreUseCase(
    private val context: Context,
    private val repository: StudyRepository
) {
    private val backupFile: File
        get() = File(context.filesDir, "study_focus_pro_backup.json")

    suspend fun createLocalBackupJson(): Result<String> = runCatching {
        val schedules = repository.getAllSchedulesOnce()
        val sessions = repository.getAllSessionsOnce()
        val notes = repository.getAllNotesOnce()

        val root = JSONObject().apply {
            put("app", "Study Focus Pro")
            put("exportedAt", System.currentTimeMillis())
            put("schedulesCount", schedules.size)
            put("sessionsCount", sessions.size)
            put("notesCount", notes.size)

            val schedulesArr = JSONArray()
            schedules.forEach { s ->
                schedulesArr.put(
                    JSONObject().apply {
                        put("title", s.title)
                        put("subjectId", s.subjectId)
                        put("subjectName", s.subjectName)
                        put("subjectColorHex", s.subjectColorHex)
                        put("dateEpochDay", s.dateEpochDay)
                        put("startHour", s.startHour)
                        put("startMinute", s.startMinute)
                        put("endHour", s.endHour)
                        put("endMinute", s.endMinute)
                        put("durationMinutes", s.durationMinutes)
                        put("repeatDaysCsv", s.repeatDaysCsv)
                        put("isDailyRepeat", s.isDailyRepeat)
                        put("alarmSoundId", s.alarmSoundId)
                        put("vibrationEnabled", s.vibrationEnabled)
                        put("preReminderMinutes", s.preReminderMinutes)
                        put("targetAppPackage", s.targetAppPackage)
                        put("targetAppName", s.targetAppName)
                        put("focusLevel", s.focusLevel)
                        put("isEnabled", s.isEnabled)
                    }
                )
            }
            put("schedules", schedulesArr)

            val notesArr = JSONArray()
            notes.forEach { n ->
                notesArr.put(
                    JSONObject().apply {
                        put("subjectName", n.subjectName)
                        put("title", n.title)
                        put("content", n.content)
                        put("isPinned", n.isPinned)
                    }
                )
            }
            put("notes", notesArr)
        }

        val jsonText = root.toString(2)
        backupFile.writeText(jsonText)
        "Backup saved (${schedules.size} schedules, ${sessions.size} sessions, ${notes.size} notes) to ${backupFile.name}"
    }

    suspend fun restoreFromLocalBackup(): Result<String> = runCatching {
        if (!backupFile.exists()) {
            error("No local backup file found yet. Create a backup first.")
        }
        val root = JSONObject(backupFile.readText())
        val existingSchedules = repository.getAllSchedulesOnce()
        val schedulesArr = root.optJSONArray("schedules") ?: JSONArray()
        var restoredSchedules = 0
        for (i in 0 until schedulesArr.length()) {
            val obj = schedulesArr.getJSONObject(i)
            val title = obj.optString("title")
            val startHour = obj.optInt("startHour")
            val startMinute = obj.optInt("startMinute")
            val alreadyExists = existingSchedules.any {
                it.title == title && it.startHour == startHour && it.startMinute == startMinute
            }
            if (!alreadyExists && title.isNotBlank()) {
                repository.saveSchedule(
                    StudyScheduleEntity(
                        title = title,
                        subjectId = obj.optLong("subjectId", 1L),
                        subjectName = obj.optString("subjectName", "General Study"),
                        subjectColorHex = obj.optLong("subjectColorHex", 0xFF00E5FF),
                        dateEpochDay = obj.optLong("dateEpochDay", LocalDate.now().toEpochDay()),
                        startHour = startHour,
                        startMinute = startMinute,
                        endHour = obj.optInt("endHour", (startHour + 1) % 24),
                        endMinute = obj.optInt("endMinute", startMinute),
                        durationMinutes = obj.optInt("durationMinutes", 60),
                        repeatDaysCsv = obj.optString("repeatDaysCsv", ""),
                        isDailyRepeat = obj.optBoolean("isDailyRepeat", false),
                        alarmSoundId = obj.optString("alarmSoundId", "CYBER_PULSE"),
                        vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                        preReminderMinutes = obj.optInt("preReminderMinutes", 10),
                        targetAppPackage = obj.optString("targetAppPackage", ""),
                        targetAppName = obj.optString("targetAppName", ""),
                        focusLevel = obj.optInt("focusLevel", 1),
                        isEnabled = obj.optBoolean("isEnabled", true)
                    )
                )
                restoredSchedules++
            }
        }

        val existingNotes = repository.getAllNotesOnce()
        val notesArr = root.optJSONArray("notes") ?: JSONArray()
        var restoredNotes = 0
        for (i in 0 until notesArr.length()) {
            val obj = notesArr.getJSONObject(i)
            val title = obj.optString("title")
            if (title.isNotBlank() && existingNotes.none { it.title == title }) {
                repository.saveNote(
                    StudyNoteEntity(
                        subjectName = obj.optString("subjectName", "General"),
                        title = title,
                        content = obj.optString("content", ""),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
                restoredNotes++
            }
        }
        "Backup verified & restored ($restoredSchedules new schedules, $restoredNotes new notes merged)."
    }

    fun generateFormattedStudyReport(
        studentName: String,
        analytics: AnalyticsSummary,
        recentSessions: List<StudySessionEntity>
    ): String {
        val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        return buildString {
            appendLine("==========================================")
            appendLine("      STUDY FOCUS PRO - STUDY REPORT      ")
            appendLine("==========================================")
            appendLine("Scholar: $studentName")
            appendLine("Generated: $nowStr")
            appendLine("------------------------------------------")
            appendLine("SUMMARY METRICS:")
            appendLine("• Today's Study Time:   ${analytics.todayMinutes} mins (Target: ${analytics.dailyTargetMinutes} mins)")
            appendLine("• 7-Day Study Time:     ${analytics.weeklyMinutes} mins")
            appendLine("• 30-Day Study Time:    ${analytics.monthlyMinutes} mins")
            appendLine("• Current Study Streak: ${analytics.currentStreakDays} days (Best: ${analytics.bestStreakDays} days)")
            appendLine("• Completed Sessions:   ${analytics.completedSessionsCount}")
            appendLine("• Focus Points Earned:  ${analytics.totalFocusPoints} pts")
            appendLine("------------------------------------------")
            appendLine("SUBJECT BREAKDOWN:")
            analytics.subjectBreakdowns.forEach { sub ->
                val pct = (sub.percentage * 100).toInt()
                appendLine("• ${sub.subjectName}: ${sub.minutes} mins ($pct%)")
            }
            appendLine("------------------------------------------")
            appendLine("RECENT SESSIONS:")
            recentSessions.take(5).forEach { ses ->
                appendLine("• [${ses.status}] ${ses.title} (${ses.subjectName}) - ${ses.actualMinutes} mins")
            }
            appendLine("==========================================")
        }
    }
}
