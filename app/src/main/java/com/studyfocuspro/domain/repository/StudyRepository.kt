package com.studyfocuspro.domain.repository

import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    val subjectsFlow: Flow<List<SubjectEntity>>
    val schedulesFlow: Flow<List<StudyScheduleEntity>>
    val sessionsFlow: Flow<List<StudySessionEntity>>
    val notesFlow: Flow<List<StudyNoteEntity>>
    val examsFlow: Flow<List<ExamCountdownEntity>>
    val monitoredAppsFlow: Flow<List<MonitoredAppEntity>>
    val achievementsFlow: Flow<List<AchievementEntity>>

    suspend fun ensureSeedData()
    suspend fun addSubject(name: String, colorHex: Long, targetWeeklyMinutes: Int): Long
    suspend fun deleteSubject(subject: SubjectEntity)

    suspend fun saveSchedule(schedule: StudyScheduleEntity): Long
    suspend fun toggleScheduleEnabled(schedule: StudyScheduleEntity, enabled: Boolean)
    suspend fun deleteSchedule(id: Long)
    suspend fun getScheduleById(id: Long): StudyScheduleEntity?
    suspend fun getEnabledSchedules(): List<StudyScheduleEntity>
    suspend fun getAllSchedulesOnce(): List<StudyScheduleEntity>

    suspend fun recordStudySession(session: StudySessionEntity): Long
    suspend fun getAllSessionsOnce(): List<StudySessionEntity>

    suspend fun saveNote(note: StudyNoteEntity): Long
    suspend fun deleteNote(note: StudyNoteEntity)
    suspend fun getAllNotesOnce(): List<StudyNoteEntity>

    suspend fun saveExam(exam: ExamCountdownEntity): Long
    suspend fun deleteExam(exam: ExamCountdownEntity)
    suspend fun getAllExamsOnce(): List<ExamCountdownEntity>

    suspend fun setAppSelection(
        packageName: String,
        appName: String,
        category: String,
        appTypeLabel: String,
        selected: Boolean
    )
    suspend fun getMonitoredAppsByCategory(category: String): List<MonitoredAppEntity>

    suspend fun refreshAchievements(todayMinutes: Int, weeklyMinutes: Int, streakDays: Int, completedSessions: Int)
}
