package com.studyfocuspro.di

import android.content.Context
import com.studyfocuspro.data.database.StudyFocusDatabase
import com.studyfocuspro.data.repository.PreferencesRepository
import com.studyfocuspro.data.repository.StudyRepositoryImpl
import com.studyfocuspro.domain.repository.StudyRepository
import com.studyfocuspro.domain.usecase.BackupRestoreUseCase
import com.studyfocuspro.domain.usecase.CalculateAnalyticsUseCase
import com.studyfocuspro.domain.usecase.ValidateScheduleOverlapUseCase
import com.studyfocuspro.service.alarm.StudyAlarmScheduler
import com.studyfocuspro.service.notification.StudyNotificationHelper
import com.studyfocuspro.utils.InstalledAppScanner
import com.studyfocuspro.utils.SoundSynthesizer

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: StudyFocusDatabase by lazy {
        StudyFocusDatabase.getInstance(appContext)
    }

    val studyRepository: StudyRepository by lazy {
        StudyRepositoryImpl(database.studyDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(appContext)
    }

    val validateScheduleOverlapUseCase: ValidateScheduleOverlapUseCase by lazy {
        ValidateScheduleOverlapUseCase()
    }

    val calculateAnalyticsUseCase: CalculateAnalyticsUseCase by lazy {
        CalculateAnalyticsUseCase()
    }

    val backupRestoreUseCase: BackupRestoreUseCase by lazy {
        BackupRestoreUseCase(appContext, studyRepository)
    }

    val soundSynthesizer: SoundSynthesizer by lazy {
        SoundSynthesizer(appContext)
    }

    val installedAppScanner: InstalledAppScanner by lazy {
        InstalledAppScanner(appContext)
    }

    val notificationHelper: StudyNotificationHelper by lazy {
        StudyNotificationHelper(appContext)
    }

    val alarmScheduler: StudyAlarmScheduler by lazy {
        StudyAlarmScheduler(appContext)
    }

    // Fast synchronous in-memory caches for 0ms AccessibilityService app blocking
    @Volatile
    var blockedAppsCache: Map<String, String> = emptyMap()

    @Volatile
    var isAppBlockerAlwaysOnCache: Boolean = false
}
