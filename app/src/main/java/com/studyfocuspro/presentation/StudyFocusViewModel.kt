package com.studyfocuspro.presentation

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity
import com.studyfocuspro.di.AppContainer
import com.studyfocuspro.domain.model.AmbientMusicOption
import com.studyfocuspro.domain.model.AnalyticsSummary
import com.studyfocuspro.domain.model.DailyStudyPoint
import com.studyfocuspro.domain.model.InstalledAppInfo
import com.studyfocuspro.domain.model.UserPreferencesState
import com.studyfocuspro.domain.usecase.ValidateScheduleOverlapUseCase
import com.studyfocuspro.receiver.StudyDeviceAdminReceiver
import com.studyfocuspro.service.focus.ActiveFocusState
import com.studyfocuspro.service.focus.FocusMonitorService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PomodoroPreset(
    val label: String,
    val studyMinutes: Int,
    val breakMinutes: Int
)

data class PomodoroUiState(
    val studyMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val isBreakPhase: Boolean = false,
    val isRunning: Boolean = false,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val completedPomodorosToday: Int = 0,
    val selectedSubjectName: String = "Algorithms & Data Structures",
    val selectedSubjectColorHex: Long = 0xFF00E5FF
)

class StudyFocusViewModel(
    private val appContext: Context,
    private val container: AppContainer
) : ViewModel() {

    val preferencesState: StateFlow<UserPreferencesState> = container.preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferencesState()
        )

    val subjectsState: StateFlow<List<SubjectEntity>> = container.studyRepository.subjectsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedulesState: StateFlow<List<StudyScheduleEntity>> = container.studyRepository.schedulesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessionsState: StateFlow<List<StudySessionEntity>> = container.studyRepository.sessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notesState: StateFlow<List<StudyNoteEntity>> = container.studyRepository.notesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examsState: StateFlow<List<ExamCountdownEntity>> = container.studyRepository.examsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monitoredAppsState: StateFlow<List<MonitoredAppEntity>> = container.studyRepository.monitoredAppsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievementsState: StateFlow<List<AchievementEntity>> = container.studyRepository.achievementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeFocusState: StateFlow<ActiveFocusState> = FocusMonitorService.focusState

    val analyticsState: StateFlow<AnalyticsSummary> = combine(
        sessionsState,
        preferencesState
    ) { sessions, prefs ->
        val summary = container.calculateAnalyticsUseCase.execute(
            sessions = sessions,
            dailyTargetMinutes = prefs.dailyTargetMinutes
        )
        container.studyRepository.refreshAchievements(
            todayMinutes = summary.todayMinutes,
            weeklyMinutes = summary.weeklyMinutes,
            streakDays = summary.currentStreakDays,
            completedSessions = summary.completedSessionsCount
        )
        summary
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsSummary(
            todayMinutes = 95,
            weeklyMinutes = 715,
            monthlyMinutes = 715,
            dailyTargetMinutes = 180,
            completedSessionsCount = 6,
            missedSessionsCount = 0,
            currentStreakDays = 6,
            bestStreakDays = 6,
            totalFocusPoints = 1430,
            weeklyChart = emptyList<DailyStudyPoint>(),
            subjectBreakdowns = emptyList()
        )
    )

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _isKioskLocked = MutableStateFlow(false)
    val isKioskLocked: StateFlow<Boolean> = _isKioskLocked.asStateFlow()

    // Pomodoro Timer State
    private val _pomodoroState = MutableStateFlow(PomodoroUiState())
    val pomodoroState: StateFlow<PomodoroUiState> = _pomodoroState.asStateFlow()
    private var pomodoroJob: Job? = null

    val pomodoroPresets = listOf(
        PomodoroPreset("Classic 25 / 5", 25, 5),
        PomodoroPreset("Deep Work 50 / 10", 50, 10),
        PomodoroPreset("Ultra Focus 90 / 15", 90, 15)
    )

    init {
        viewModelScope.launch {
            monitoredAppsState.collect { monitored ->
                _installedApps.value = container.installedAppScanner.queryLaunchableApps(monitored)
            }
        }
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    fun postStatusMessage(msg: String) {
        _statusBannerMessage.value = msg
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _installedApps.value = container.installedAppScanner.queryLaunchableApps(monitoredAppsState.value)
        }
    }

    // Onboarding & Preferences
    fun completeOnboarding(studentName: String, dailyTargetMinutes: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setStudentName(studentName)
            container.preferencesRepository.setDailyTargetMinutes(dailyTargetMinutes)
            container.preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun updateDarkMode(mode: String) {
        viewModelScope.launch {
            container.preferencesRepository.setDarkMode(mode)
        }
    }

    fun updateDailyTarget(minutes: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setDailyTargetMinutes(minutes)
            postStatusMessage("Daily study target updated to $minutes minutes.")
        }
    }

    fun updateDefaultAlarmSound(soundId: String) {
        viewModelScope.launch {
            container.preferencesRepository.setDefaultAlarmSound(soundId)
            container.soundSynthesizer.previewAlarmSound(soundId)
        }
    }

    fun previewAlarmSound(soundId: String) {
        container.soundSynthesizer.previewAlarmSound(soundId)
    }

    fun updateVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setVibrationEnabled(enabled)
        }
    }

    fun updateBreakReminders(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setBreakRemindersEnabled(enabled)
        }
    }

    fun updatePreSessionReminder(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setPreSessionReminderEnabled(enabled)
        }
    }

    fun updateSelectedFocusLevel(level: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setSelectedFocusLevel(level)
        }
    }

    fun updateStrictAccessibilityConsent(granted: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setStrictAccessibilityConsent(granted)
        }
    }

    fun updateKioskExitPin(pin: String) {
        viewModelScope.launch {
            container.preferencesRepository.setKioskExitPin(pin)
            postStatusMessage("Kiosk administrator exit PIN updated.")
        }
    }

    fun setAmbientMusic(option: AmbientMusicOption) {
        viewModelScope.launch {
            container.preferencesRepository.setActiveAmbientMusic(option.id)
            container.soundSynthesizer.startAmbientMusic(option)
        }
    }

    fun stopAmbientMusic() {
        viewModelScope.launch {
            container.preferencesRepository.setActiveAmbientMusic(AmbientMusicOption.SILENT.id)
            container.soundSynthesizer.stopAmbientMusic()
        }
    }

    // Subjects, Notes, Exams
    fun addSubject(name: String, colorHex: Long, targetWeeklyMinutes: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            container.studyRepository.addSubject(name, colorHex, targetWeeklyMinutes)
            postStatusMessage("Subject \"${name.trim()}\" added.")
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            container.studyRepository.deleteSubject(subject)
        }
    }

    fun saveStudyNote(title: String, content: String, subjectName: String, isPinned: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            container.studyRepository.saveNote(
                StudyNoteEntity(
                    subjectName = subjectName,
                    title = title.trim(),
                    content = content.trim(),
                    isPinned = isPinned
                )
            )
            postStatusMessage("Study note saved.")
        }
    }

    fun deleteStudyNote(note: StudyNoteEntity) {
        viewModelScope.launch {
            container.studyRepository.deleteNote(note)
        }
    }

    fun saveExamCountdown(title: String, subjectName: String, daysFromNow: Int, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val targetMs = System.currentTimeMillis() + daysFromNow.coerceAtLeast(1) * 86_400_000L
            container.studyRepository.saveExam(
                ExamCountdownEntity(
                    examTitle = title.trim(),
                    subjectName = subjectName,
                    examTimestampMillis = targetMs,
                    syllabusNotes = notes.trim()
                )
            )
            postStatusMessage("Exam countdown added.")
        }
    }

    fun deleteExamCountdown(exam: ExamCountdownEntity) {
        viewModelScope.launch {
            container.studyRepository.deleteExam(exam)
        }
    }

    // Schedule creation with overlap validation + AlarmManager scheduling
    fun validateAndSaveSchedule(
        title: String,
        subject: SubjectEntity,
        dateEpochDay: Long,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        isDailyRepeat: Boolean,
        repeatDaysCsv: String,
        alarmSoundId: String,
        vibrationEnabled: Boolean,
        preReminderMinutes: Int,
        targetAppPackage: String,
        targetAppName: String,
        focusLevel: Int,
        onSuccess: () -> Unit,
        onValidationError: (String) -> Unit
    ) {
        val validation = container.validateScheduleOverlapUseCase.execute(
            candidateTitle = title,
            startHour = startHour,
            startMinute = startMinute,
            endHour = endHour,
            endMinute = endMinute,
            dateEpochDay = dateEpochDay,
            isDailyRepeat = isDailyRepeat,
            repeatDaysCsv = repeatDaysCsv,
            existingSchedules = schedulesState.value
        )

        if (validation is ValidateScheduleOverlapUseCase.ValidationResult.Invalid) {
            onValidationError(validation.message)
            return
        }

        val durationMinutes = (endHour * 60 + endMinute) - (startHour * 60 + startMinute)
        viewModelScope.launch {
            val entity = StudyScheduleEntity(
                title = title.trim(),
                subjectId = subject.id,
                subjectName = subject.name,
                subjectColorHex = subject.colorHex,
                dateEpochDay = dateEpochDay,
                startHour = startHour,
                startMinute = startMinute,
                endHour = endHour,
                endMinute = endMinute,
                durationMinutes = durationMinutes,
                repeatDaysCsv = repeatDaysCsv,
                isDailyRepeat = isDailyRepeat,
                alarmSoundId = alarmSoundId,
                vibrationEnabled = vibrationEnabled,
                preReminderMinutes = preReminderMinutes,
                targetAppPackage = targetAppPackage,
                targetAppName = targetAppName,
                focusLevel = focusLevel,
                isEnabled = true
            )
            val newId = container.studyRepository.saveSchedule(entity)
            val savedEntity = entity.copy(id = newId)
            container.alarmScheduler.scheduleOrUpdate(savedEntity)
            postStatusMessage("Scheduled \"${savedEntity.title}\" & armed Smart Alarm.")
            onSuccess()
        }
    }

    fun toggleScheduleEnabled(schedule: StudyScheduleEntity, enabled: Boolean) {
        viewModelScope.launch {
            container.studyRepository.toggleScheduleEnabled(schedule, enabled)
            val updated = schedule.copy(isEnabled = enabled)
            if (enabled) {
                container.alarmScheduler.scheduleOrUpdate(updated)
            } else {
                container.alarmScheduler.cancelSchedule(updated.id)
            }
        }
    }

    fun deleteSchedule(scheduleId: Long) {
        viewModelScope.launch {
            container.alarmScheduler.cancelSchedule(scheduleId)
            container.studyRepository.deleteSchedule(scheduleId)
            postStatusMessage("Schedule removed.")
        }
    }

    fun triggerTestAlarmNow(schedule: StudyScheduleEntity?) {
        val soundId = schedule?.alarmSoundId ?: preferencesState.value.defaultAlarmSoundId
        val title = schedule?.title ?: "Instant Focus Session"
        val subject = schedule?.subjectName ?: "Algorithms & Data Structures"
        val duration = schedule?.durationMinutes ?: 45
        val pkg = schedule?.targetAppPackage ?: ""
        val appName = schedule?.targetAppName ?: ""

        container.soundSynthesizer.triggerAlarmFeedback(soundId, vibrate = true)
        container.notificationHelper.showScheduledAlarmNotification(
            scheduleId = schedule?.id ?: 99L,
            title = title,
            subjectName = subject,
            durationMinutes = duration,
            targetAppPackage = pkg,
            targetAppName = appName
        )
        postStatusMessage("Smart Alarm triggered! Check your high-priority notification.")
    }

    // Installed App Selection & Launching
    fun toggleAppMonitoring(
        appInfo: InstalledAppInfo,
        category: String, // "STUDY_TOOL" or "DISTRACTING"
        selected: Boolean
    ) {
        viewModelScope.launch {
            container.studyRepository.setAppSelection(
                packageName = appInfo.packageName,
                appName = appInfo.appName,
                category = category,
                appTypeLabel = appInfo.categoryTag,
                selected = selected
            )
        }
    }

    fun launchStudyApp(packageName: String, appName: String) {
        val result = container.installedAppScanner.launchTargetApplication(packageName)
        result.onFailure { err ->
            postStatusMessage(err.message ?: "Unable to open $appName.")
        }
    }

    // Active Focus Session Service Control
    fun startActiveFocusSession(
        title: String,
        subject: SubjectEntity?,
        durationMinutes: Int,
        focusLevel: Int,
        targetAppPackage: String = "",
        targetAppName: String = ""
    ) {
        val subName = subject?.name ?: "Algorithms & Data Structures"
        val subColor = subject?.colorHex ?: 0xFF00E5FF
        val subId = subject?.id ?: 1L

        val serviceIntent = Intent(appContext, FocusMonitorService::class.java).apply {
            action = FocusMonitorService.ACTION_START_FOCUS
            putExtra("title", title)
            putExtra("subjectId", subId)
            putExtra("subjectName", subName)
            putExtra("subjectColorHex", subColor)
            putExtra("durationMinutes", durationMinutes)
            putExtra("focusLevel", focusLevel)
            putExtra("targetAppPackage", targetAppPackage)
            putExtra("targetAppName", targetAppName)
        }
        runCatching {
            ContextCompat.startForegroundService(appContext, serviceIntent)
        }
    }

    fun pauseActiveFocusSession() {
        val intent = Intent(appContext, FocusMonitorService::class.java).apply {
            action = FocusMonitorService.ACTION_PAUSE_FOCUS
        }
        appContext.startService(intent)
    }

    fun resumeActiveFocusSession() {
        val intent = Intent(appContext, FocusMonitorService::class.java).apply {
            action = FocusMonitorService.ACTION_RESUME_FOCUS
        }
        appContext.startService(intent)
    }

    fun clearDistractionWarning() {
        val intent = Intent(appContext, FocusMonitorService::class.java).apply {
            action = FocusMonitorService.ACTION_CLEAR_WARNING
        }
        appContext.startService(intent)
    }

    fun completeOrStopActiveFocusSession(saveProgress: Boolean) {
        val current = activeFocusState.value
        if (saveProgress && current.isRunning) {
            val elapsedSeconds = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(60)
            val actualMins = (elapsedSeconds / 60).coerceAtLeast(1)
            val plannedMins = (current.totalSeconds / 60).coerceAtLeast(1)
            val status = if (current.remainingSeconds <= 60) "COMPLETED" else "PARTIAL"
            val now = System.currentTimeMillis()

            viewModelScope.launch {
                container.studyRepository.recordStudySession(
                    StudySessionEntity(
                        title = current.sessionTitle,
                        subjectId = current.subjectId,
                        subjectName = current.subjectName,
                        subjectColorHex = current.subjectColorHex,
                        startTimeMillis = now - elapsedSeconds * 1000L,
                        endTimeMillis = now,
                        plannedMinutes = plannedMins,
                        actualMinutes = actualMins,
                        status = status,
                        focusLevel = current.focusLevel,
                        focusPointsEarned = actualMins * (current.focusLevel + 1),
                        sessionType = "FOCUS",
                        dateEpochDay = LocalDate.now().toEpochDay()
                    )
                )
                container.soundSynthesizer.playSessionCompleteChime(
                    vibrate = preferencesState.value.vibrationEnabled
                )
                postStatusMessage("Session logged: $actualMins mins of ${current.subjectName} (+${actualMins * (current.focusLevel + 1)} Focus Points).")
            }
        }
        stopAmbientMusic()
        val intent = Intent(appContext, FocusMonitorService::class.java).apply {
            action = FocusMonitorService.ACTION_STOP_FOCUS
        }
        appContext.startService(intent)
    }

    // Level 3 Dedicated Device Kiosk (Lock Task Mode)
    fun enterDedicatedKioskLockTask(activity: Activity) {
        runCatching {
            val dpm = activity.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val adminComponent = ComponentName(activity, StudyDeviceAdminReceiver::class.java)
            if (dpm != null && dpm.isDeviceOwnerApp(activity.packageName)) {
                val allowedPackages = monitoredAppsState.value
                    .filter { it.category == "STUDY_TOOL" }
                    .map { it.packageName }
                    .plus(activity.packageName)
                    .distinct()
                    .toTypedArray()
                dpm.setLockTaskPackages(adminComponent, allowedPackages)
            }
            activity.startLockTask()
            _isKioskLocked.value = true
            postStatusMessage("Level 3 Lock Task / Screen Pinning active.")
        }.onFailure {
            _isKioskLocked.value = true
            postStatusMessage("Screen Pinning requested. Use Administrator PIN to exit.")
        }
    }

    fun exitDedicatedKioskLockTask(activity: Activity, enteredPin: String): Boolean {
        val expectedPin = preferencesState.value.kioskExitPin
        if (enteredPin != expectedPin) {
            postStatusMessage("Invalid Administrator Exit PIN.")
            return false
        }
        runCatching {
            activity.stopLockTask()
        }
        _isKioskLocked.value = false
        postStatusMessage("Exited Level 3 Kiosk Mode safely.")
        return true
    }

    // Pomodoro Timer Engine
    fun selectPomodoroPreset(studyMinutes: Int, breakMinutes: Int) {
        pomodoroJob?.cancel()
        _pomodoroState.value = _pomodoroState.value.copy(
            studyMinutes = studyMinutes.coerceIn(5, 180),
            breakMinutes = breakMinutes.coerceIn(1, 60),
            isBreakPhase = false,
            isRunning = false,
            totalSeconds = studyMinutes.coerceIn(5, 180) * 60,
            remainingSeconds = studyMinutes.coerceIn(5, 180) * 60
        )
    }

    fun selectPomodoroSubject(subject: SubjectEntity) {
        _pomodoroState.value = _pomodoroState.value.copy(
            selectedSubjectName = subject.name,
            selectedSubjectColorHex = subject.colorHex
        )
    }

    fun togglePomodoroRunning() {
        val current = _pomodoroState.value
        if (current.isRunning) {
            pomodoroJob?.cancel()
            _pomodoroState.value = current.copy(isRunning = false)
        } else {
            _pomodoroState.value = current.copy(isRunning = true)
            startPomodoroTicker()
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        val current = _pomodoroState.value
        val targetSecs = (if (current.isBreakPhase) current.breakMinutes else current.studyMinutes) * 60
        _pomodoroState.value = current.copy(
            isRunning = false,
            totalSeconds = targetSecs,
            remainingSeconds = targetSecs
        )
    }

    fun skipPomodoroBreak() {
        pomodoroJob?.cancel()
        val current = _pomodoroState.value
        val studySecs = current.studyMinutes * 60
        _pomodoroState.value = current.copy(
            isBreakPhase = false,
            isRunning = false,
            totalSeconds = studySecs,
            remainingSeconds = studySecs
        )
    }

    fun switchToPomodoroBreakNow() {
        pomodoroJob?.cancel()
        val current = _pomodoroState.value
        val breakSecs = current.breakMinutes * 60
        _pomodoroState.value = current.copy(
            isBreakPhase = true,
            isRunning = true,
            totalSeconds = breakSecs,
            remainingSeconds = breakSecs
        )
        startPomodoroTicker()
    }

    private fun startPomodoroTicker() {
        pomodoroJob?.cancel()
        pomodoroJob = viewModelScope.launch {
            while (isActive && _pomodoroState.value.isRunning) {
                delay(1000L)
                val state = _pomodoroState.value
                if (!state.isRunning) break
                if (state.remainingSeconds > 1) {
                    _pomodoroState.value = state.copy(remainingSeconds = state.remainingSeconds - 1)
                } else {
                    // Phase finished
                    container.soundSynthesizer.playSessionCompleteChime(
                        vibrate = preferencesState.value.vibrationEnabled
                    )
                    if (!state.isBreakPhase) {
                        // Record completed study block
                        val now = System.currentTimeMillis()
                        container.studyRepository.recordStudySession(
                            StudySessionEntity(
                                title = "Pomodoro (${state.studyMinutes}m)",
                                subjectId = 1L,
                                subjectName = state.selectedSubjectName,
                                subjectColorHex = state.selectedSubjectColorHex,
                                startTimeMillis = now - state.studyMinutes * 60_000L,
                                endTimeMillis = now,
                                plannedMinutes = state.studyMinutes,
                                actualMinutes = state.studyMinutes,
                                status = "COMPLETED",
                                focusLevel = preferencesState.value.selectedFocusLevel,
                                focusPointsEarned = state.studyMinutes * 3,
                                sessionType = "POMODORO",
                                dateEpochDay = LocalDate.now().toEpochDay()
                            )
                        )
                        val breakSecs = state.breakMinutes * 60
                        _pomodoroState.value = state.copy(
                            isBreakPhase = true,
                            isRunning = false,
                            totalSeconds = breakSecs,
                            remainingSeconds = breakSecs,
                            completedPomodorosToday = state.completedPomodorosToday + 1
                        )
                        postStatusMessage("Pomodoro complete! +${state.studyMinutes * 3} Focus Points. Time for a ${state.breakMinutes}m recovery break.")
                    } else {
                        val studySecs = state.studyMinutes * 60
                        _pomodoroState.value = state.copy(
                            isBreakPhase = false,
                            isRunning = false,
                            totalSeconds = studySecs,
                            remainingSeconds = studySecs
                        )
                        postStatusMessage("Break finished! Ready for your next Pomodoro focus sprint.")
                    }
                    break
                }
            }
        }
    }

    // Backup, Restore & Export Study Report
    fun backupDataLocally() {
        viewModelScope.launch {
            val res = container.backupRestoreUseCase.createLocalBackupJson()
            postStatusMessage(res.getOrElse { "Backup error: ${it.message}" })
        }
    }

    fun restoreDataLocally() {
        viewModelScope.launch {
            val res = container.backupRestoreUseCase.restoreFromLocalBackup()
            postStatusMessage(res.getOrElse { "Restore notice: ${it.message}" })
        }
    }

    fun buildShareableReportText(): String {
        return container.backupRestoreUseCase.generateFormattedStudyReport(
            studentName = preferencesState.value.studentName,
            analytics = analyticsState.value,
            recentSessions = sessionsState.value
        )
    }

    class Factory(
        private val appContext: Context,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudyFocusViewModel(appContext, container) as T
        }
    }
}
