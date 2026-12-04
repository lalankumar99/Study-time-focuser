package com.studyfocuspro.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.studyfocuspro.StudyFocusApp
import com.studyfocuspro.service.focus.FocusMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Optional, explicit-consent AccessibilityService strictly for Level 2 Strict Focus Mode.
 *
 * PRIVACY & SECURITY GUARANTEES:
 * - Never reads window content (`canRetrieveWindowContent="false"` in XML).
 * - Never logs or stores package transitions outside active Level 2 Strict Focus sessions.
 * - Only runs when the user has explicitly granted in-app consent AND an active Level 2 Strict Focus session is running.
 */
class StudyFocusAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkgName = event.packageName?.toString() ?: return
        if (pkgName == packageName) return

        val focusState = FocusMonitorService.focusState.value
        if (!focusState.isRunning || focusState.isPaused || focusState.focusLevel < 2) return

        val app = applicationContext as? StudyFocusApp ?: return
        scope.launch {
            val prefs = app.container.preferencesRepository.preferencesFlow.first()
            if (!prefs.strictAccessibilityConsentGranted) return@launch

            val distractingApps = app.container.studyRepository.getMonitoredAppsByCategory("DISTRACTING")
            val matched = distractingApps.firstOrNull { it.packageName == pkgName }
            if (matched != null) {
                FocusMonitorService.notifyDistractionFromAccessibility(
                    appName = matched.appName,
                    context = applicationContext
                )
            }
        }
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
