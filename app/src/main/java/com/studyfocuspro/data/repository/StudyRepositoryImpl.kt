package com.studyfocuspro.data.repository

import com.studyfocuspro.data.dao.StudyDao
import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity
import com.studyfocuspro.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow

class StudyRepositoryImpl(
    private val dao: StudyDao
) : StudyRepository {

    override val subjectsFlow: Flow<List<SubjectEntity>> = dao.observeSubjects()
    override val schedulesFlow: Flow<List<StudyScheduleEntity>> = dao.observeSchedules()
    override val sessionsFlow: Flow<List<StudySessionEntity>> = dao.observeSessions()
    override val notesFlow: Flow<List<StudyNoteEntity>> = dao.observeNotes()
    override val examsFlow: Flow<List<ExamCountdownEntity>> = dao.observeExams()
    override val monitoredAppsFlow: Flow<List<MonitoredAppEntity>> = dao.observeMonitoredApps()
    override val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()

    override suspend fun ensureSeedData() {
        // Seed only starter subjects and empty achievement goals (NO fake sessions, streaks, or schedules!)
        val existingSubjects = dao.getSubjectsList()
        if (existingSubjects.isEmpty()) {
            dao.insertSubject(SubjectEntity(name = "Mathematics", colorHex = 0xFF38BDF8, targetWeeklyMinutes = 300))
            dao.insertSubject(SubjectEntity(name = "Science", colorHex = 0xFF3B82F6, targetWeeklyMinutes = 240))
            dao.insertSubject(SubjectEntity(name = "Computer", colorHex = 0xFF8B5CF6, targetWeeklyMinutes = 300))
            dao.insertSubject(SubjectEntity(name = "English", colorHex = 0xFF10B981, targetWeeklyMinutes = 180))
        }

        val existingAchievements = dao.getAchievementsList()
        if (existingAchievements.isEmpty()) {
            val defaultBadges = listOf(
                AchievementEntity(
                    id = "DAILY_IGNITION",
                    title = "First Hour Done",
                    description = "Study for 60 minutes in one day.",
                    badgeCategory = "DAILY",
                    requiredPointsOrCount = 60,
                    currentProgress = 0,
                    isUnlocked = false
                ),
                AchievementEntity(
                    id = "DEEP_WORK_MARATHON",
                    title = "Daily Goal Hero",
                    description = "Reach 120 minutes of study in one day.",
                    badgeCategory = "DAILY",
                    requiredPointsOrCount = 120,
                    currentProgress = 0,
                    isUnlocked = false
                ),
                AchievementEntity(
                    id = "STREAK_SCHOLAR_5",
                    title = "5-Day Streak",
                    description = "Study for 5 days in a row.",
                    badgeCategory = "STREAK",
                    requiredPointsOrCount = 5,
                    currentProgress = 0,
                    isUnlocked = false
                ),
                AchievementEntity(
                    id = "WEEKLY_TITAN",
                    title = "Weekly Study Star",
                    description = "Study 500 minutes in a single week.",
                    badgeCategory = "WEEKLY",
                    requiredPointsOrCount = 500,
                    currentProgress = 0,
                    isUnlocked = false
                ),
                AchievementEntity(
                    id = "SESSION_MASTER_10",
                    title = "10 Sessions Done",
                    description = "Finish 10 study sessions.",
                    badgeCategory = "MILESTONE",
                    requiredPointsOrCount = 10,
                    currentProgress = 0,
                    isUnlocked = false
                ),
                AchievementEntity(
                    id = "SCHOLAR_CENTURION",
                    title = "1,500 Points Club",
                    description = "Earn 1,500 Focus Points.",
                    badgeCategory = "MILESTONE",
                    requiredPointsOrCount = 1500,
                    currentProgress = 0,
                    isUnlocked = false
                )
            )
            dao.upsertAchievements(defaultBadges)
        }
    }

    override suspend fun addSubject(name: String, colorHex: Long, targetWeeklyMinutes: Int): Long {
        return dao.insertSubject(
            SubjectEntity(
                name = name.trim(),
                colorHex = colorHex,
                targetWeeklyMinutes = targetWeeklyMinutes
            )
        )
    }

    override suspend fun deleteSubject(subject: SubjectEntity) {
        dao.deleteSubject(subject)
    }

    override suspend fun saveSchedule(schedule: StudyScheduleEntity): Long {
        return dao.insertSchedule(schedule)
    }

    override suspend fun toggleScheduleEnabled(schedule: StudyScheduleEntity, enabled: Boolean) {
        dao.updateSchedule(schedule.copy(isEnabled = enabled))
    }

    override suspend fun deleteSchedule(id: Long) {
        dao.deleteScheduleById(id)
    }

    override suspend fun getScheduleById(id: Long): StudyScheduleEntity? {
        return dao.getScheduleById(id)
    }

    override suspend fun getEnabledSchedules(): List<StudyScheduleEntity> {
        return dao.getEnabledSchedules()
    }

    override suspend fun getAllSchedulesOnce(): List<StudyScheduleEntity> {
        return dao.getAllSchedulesOnce()
    }

    override suspend fun recordStudySession(session: StudySessionEntity): Long {
        return dao.insertSession(session)
    }

    override suspend fun getAllSessionsOnce(): List<StudySessionEntity> {
        return dao.getAllSessionsOnce()
    }

    override suspend fun saveNote(note: StudyNoteEntity): Long {
        return dao.insertNote(note)
    }

    override suspend fun deleteNote(note: StudyNoteEntity) {
        dao.deleteNote(note)
    }

    override suspend fun getAllNotesOnce(): List<StudyNoteEntity> {
        return dao.getAllNotesOnce()
    }

    override suspend fun saveExam(exam: ExamCountdownEntity): Long {
        return dao.insertExam(exam)
    }

    override suspend fun deleteExam(exam: ExamCountdownEntity) {
        dao.deleteExam(exam)
    }

    override suspend fun getAllExamsOnce(): List<ExamCountdownEntity> {
        return dao.getAllExamsOnce()
    }

    override suspend fun setAppSelection(
        packageName: String,
        appName: String,
        category: String,
        appTypeLabel: String,
        selected: Boolean
    ) {
        if (selected) {
            dao.upsertMonitoredApp(
                MonitoredAppEntity(
                    packageName = packageName,
                    appName = appName,
                    category = category,
                    appTypeLabel = appTypeLabel
                )
            )
        } else {
            dao.removeMonitoredApp(packageName, category)
        }
    }

    override suspend fun getMonitoredAppsByCategory(category: String): List<MonitoredAppEntity> {
        return dao.getMonitoredAppsByCategory(category)
    }

    override suspend fun refreshAchievements(
        todayMinutes: Int,
        weeklyMinutes: Int,
        streakDays: Int,
        completedSessions: Int
    ) {
        val current = dao.getAchievementsList()
        if (current.isEmpty()) return
        val totalPoints = weeklyMinutes * 2 + completedSessions * 25
        val now = System.currentTimeMillis()
        val updated = current.map { badge ->
            val progress = when (badge.id) {
                "DAILY_IGNITION", "DEEP_WORK_MARATHON" -> todayMinutes
                "STREAK_SCHOLAR_5" -> streakDays
                "WEEKLY_TITAN" -> weeklyMinutes
                "SESSION_MASTER_10" -> completedSessions
                "SCHOLAR_CENTURION" -> totalPoints
                else -> badge.currentProgress
            }
            val unlocked = badge.isUnlocked || progress >= badge.requiredPointsOrCount
            badge.copy(
                currentProgress = progress,
                isUnlocked = unlocked,
                unlockedAtMillis = if (unlocked && badge.unlockedAtMillis == null) now else badge.unlockedAtMillis
            )
        }
        dao.upsertAchievements(updated)
    }
}
