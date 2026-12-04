package com.studyfocuspro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.SkipQueryVerification
import androidx.room.Update
import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@SkipQueryVerification
@Dao
interface StudyDao {

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY name ASC")
    suspend fun getSubjectsList(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    // Schedules
    @Query("SELECT * FROM study_schedules ORDER BY startHour ASC, startMinute ASC")
    fun observeSchedules(): Flow<List<StudyScheduleEntity>>

    @Query("SELECT * FROM study_schedules WHERE isEnabled = 1")
    suspend fun getEnabledSchedules(): List<StudyScheduleEntity>

    @Query("SELECT * FROM study_schedules")
    suspend fun getAllSchedulesOnce(): List<StudyScheduleEntity>

    @Query("SELECT * FROM study_schedules WHERE id = :id LIMIT 1")
    suspend fun getScheduleById(id: Long): StudyScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: StudyScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: StudyScheduleEntity)

    @Query("DELETE FROM study_schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)

    // Study Sessions
    @Query("SELECT * FROM study_sessions ORDER BY startTimeMillis DESC")
    fun observeSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY startTimeMillis DESC")
    suspend fun getAllSessionsOnce(): List<StudySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    // Study Notes
    @Query("SELECT * FROM study_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<StudyNoteEntity>>

    @Query("SELECT * FROM study_notes ORDER BY updatedAt DESC")
    suspend fun getAllNotesOnce(): List<StudyNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNoteEntity): Long

    @Delete
    suspend fun deleteNote(note: StudyNoteEntity)

    // Exam Countdowns
    @Query("SELECT * FROM exam_countdowns ORDER BY examTimestampMillis ASC")
    fun observeExams(): Flow<List<ExamCountdownEntity>>

    @Query("SELECT * FROM exam_countdowns ORDER BY examTimestampMillis ASC")
    suspend fun getAllExamsOnce(): List<ExamCountdownEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamCountdownEntity): Long

    @Delete
    suspend fun deleteExam(exam: ExamCountdownEntity)

    // Monitored Apps (Study Tools & Distracting Apps)
    @Query("SELECT * FROM monitored_apps ORDER BY appName ASC")
    fun observeMonitoredApps(): Flow<List<MonitoredAppEntity>>

    @Query("SELECT * FROM monitored_apps WHERE category = :category ORDER BY appName ASC")
    suspend fun getMonitoredAppsByCategory(category: String): List<MonitoredAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonitoredApp(app: MonitoredAppEntity)

    @Query("DELETE FROM monitored_apps WHERE packageName = :packageName AND category = :category")
    suspend fun removeMonitoredApp(packageName: String, category: String)

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, requiredPointsOrCount ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsList(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)
}
