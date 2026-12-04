package com.studyfocuspro

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import com.studyfocuspro.di.AppContainer
import com.studyfocuspro.service.focus.FocusMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StudyFocusApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.studyRepository.ensureSeedData()
        }
        // Keep fast synchronous blocker caches in sync with Room & DataStore
        appScope.launch {
            container.studyRepository.monitoredAppsFlow.collect { apps ->
                container.blockedAppsCache = apps
                    .filter { it.category == "DISTRACTING" }
                    .associate { it.packageName to it.appName }
            }
        }
        appScope.launch {
            container.preferencesRepository.preferencesFlow.collect { prefs ->
                container.isAppBlockerAlwaysOnCache = prefs.isAppBlockerAlwaysOn
                if (prefs.isAppBlockerAlwaysOn && !FocusMonitorService.focusState.value.isRunning) {
                    runCatching {
                        ContextCompat.startForegroundService(
                            this@StudyFocusApp,
                            Intent(this@StudyFocusApp, FocusMonitorService::class.java).apply {
                                action = FocusMonitorService.ACTION_START_ALWAYS_ON_BLOCKER
                            }
                        )
                    }
                }
            }
        }
    }
}
