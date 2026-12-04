package com.studyfocuspro.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.SkipQueryVerification
import com.studyfocuspro.data.dao.StudyDao
import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity

@SkipQueryVerification
@Database(
    entities = [
        SubjectEntity::class,
        StudyScheduleEntity::class,
        StudySessionEntity::class,
        StudyNoteEntity::class,
        ExamCountdownEntity::class,
        MonitoredAppEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyFocusDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: StudyFocusDatabase? = null

        fun getInstance(context: Context): StudyFocusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyFocusDatabase::class.java,
                    "study_focus_pro.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
