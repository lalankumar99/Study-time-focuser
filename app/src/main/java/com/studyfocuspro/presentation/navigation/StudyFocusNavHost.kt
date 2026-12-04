package com.studyfocuspro.presentation.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.studyfocuspro.presentation.StudyFocusViewModel
import com.studyfocuspro.presentation.analytics.AchievementsScreen
import com.studyfocuspro.presentation.analytics.StudyAnalyticsScreen
import com.studyfocuspro.presentation.analytics.StudyHistoryScreen
import com.studyfocuspro.presentation.dashboard.HomeDashboardScreen
import com.studyfocuspro.presentation.focus.ActiveStudyScreen
import com.studyfocuspro.presentation.focus.FocusModeScreen
import com.studyfocuspro.presentation.onboarding.OnboardingScreen
import com.studyfocuspro.presentation.onboarding.PermissionSetupScreen
import com.studyfocuspro.presentation.onboarding.SplashScreen
import com.studyfocuspro.presentation.scheduler.AppSelectionScreen
import com.studyfocuspro.presentation.scheduler.CreateScheduleScreen
import com.studyfocuspro.presentation.scheduler.StudyScheduleScreen
import com.studyfocuspro.presentation.settings.AboutScreen
import com.studyfocuspro.presentation.settings.SettingsScreen
import com.studyfocuspro.presentation.timer.BreakScreen
import com.studyfocuspro.presentation.timer.PomodoroScreen

private data class TopLevelNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelNavDestination(
        route = ScreenRoutes.HOME_DASHBOARD,
        label = "Dashboard",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    TopLevelNavDestination(
        route = ScreenRoutes.STUDY_SCHEDULE,
        label = "Schedule",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_schedule"
    ),
    TopLevelNavDestination(
        route = ScreenRoutes.POMODORO,
        label = "Pomodoro",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_pomodoro"
    ),
    TopLevelNavDestination(
        route = ScreenRoutes.STUDY_ANALYTICS,
        label = "Analytics",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_analytics"
    ),
    TopLevelNavDestination(
        route = ScreenRoutes.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun StudyFocusNavHost(
    viewModel: StudyFocusViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjectsState.collectAsStateWithLifecycle()
    val schedules by viewModel.schedulesState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsState.collectAsStateWithLifecycle()
    val notes by viewModel.notesState.collectAsStateWithLifecycle()
    val exams by viewModel.examsState.collectAsStateWithLifecycle()
    val monitoredApps by viewModel.monitoredAppsState.collectAsStateWithLifecycle()
    val achievements by viewModel.achievementsState.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsState.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val activeFocusState by viewModel.activeFocusState.collectAsStateWithLifecycle()
    val pomodoroState by viewModel.pomodoroState.collectAsStateWithLifecycle()
    val isKioskLocked by viewModel.isKioskLocked.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val showNavigationChrome = currentRoute in TOP_LEVEL_DESTINATIONS.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigationChrome && !isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationChrome && isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ScreenRoutes.SPLASH
                    ) {
                        composable(ScreenRoutes.SPLASH) {
                            SplashScreen(
                                onboardingCompleted = preferences.onboardingCompleted,
                                onNavigateNext = { completed ->
                                    val target = if (completed) {
                                        ScreenRoutes.HOME_DASHBOARD
                                    } else {
                                        ScreenRoutes.HOME_DASHBOARD // Default immediately ready while still allowing Onboarding from Settings/First-run
                                    }
                                    navController.navigate(target) {
                                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(ScreenRoutes.ONBOARDING) {
                            OnboardingScreen(
                                initialName = preferences.studentName,
                                initialDailyTarget = preferences.dailyTargetMinutes,
                                onContinueToPermissions = { name, targetMins ->
                                    viewModel.completeOnboarding(name, targetMins)
                                    navController.navigate(ScreenRoutes.PERMISSION_SETUP)
                                }
                            )
                        }

                        composable(ScreenRoutes.PERMISSION_SETUP) {
                            PermissionSetupScreen(
                                onFinishSetup = {
                                    navController.navigate(ScreenRoutes.HOME_DASHBOARD) {
                                        popUpTo(ScreenRoutes.HOME_DASHBOARD) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.HOME_DASHBOARD) {
                            HomeDashboardScreen(
                                preferences = preferences,
                                analytics = analytics,
                                schedules = schedules,
                                recentSessions = sessions,
                                exams = exams,
                                subjects = subjects,
                                onStartFocusClick = { schedule ->
                                    val sub = subjects.firstOrNull { it.id == schedule?.subjectId } ?: subjects.firstOrNull()
                                    viewModel.startActiveFocusSession(
                                        title = schedule?.title ?: "Deep Study Sprint",
                                        subject = sub,
                                        durationMinutes = schedule?.durationMinutes ?: 45,
                                        focusLevel = schedule?.focusLevel ?: preferences.selectedFocusLevel,
                                        targetAppPackage = schedule?.targetAppPackage ?: "",
                                        targetAppName = schedule?.targetAppName ?: ""
                                    )
                                    navController.navigate(ScreenRoutes.ACTIVE_STUDY)
                                },
                                onQuickTimerStart = { mins, sub ->
                                    viewModel.startActiveFocusSession(
                                        title = "Quick ${mins}m Study Sprint",
                                        subject = sub,
                                        durationMinutes = mins,
                                        focusLevel = preferences.selectedFocusLevel
                                    )
                                    navController.navigate(ScreenRoutes.ACTIVE_STUDY)
                                },
                                onTestAlarmClick = { schedule ->
                                    viewModel.triggerTestAlarmNow(schedule)
                                },
                                onNavigateToCreateSchedule = {
                                    navController.navigate(ScreenRoutes.CREATE_SCHEDULE)
                                },
                                onNavigateToAppSelection = {
                                    viewModel.refreshInstalledApps()
                                    navController.navigate(ScreenRoutes.APP_SELECTION)
                                },
                                onNavigateToFocusMode = {
                                    navController.navigate(ScreenRoutes.FOCUS_MODE)
                                },
                                onNavigateToAchievements = {
                                    navController.navigate(ScreenRoutes.ACHIEVEMENTS)
                                },
                                onNavigateToHistory = {
                                    navController.navigate(ScreenRoutes.STUDY_HISTORY)
                                },
                                onNavigateToPomodoro = {
                                    navController.navigate(ScreenRoutes.POMODORO)
                                }
                            )
                        }

                        composable(ScreenRoutes.STUDY_SCHEDULE) {
                            StudyScheduleScreen(
                                schedules = schedules,
                                exams = exams,
                                subjects = subjects,
                                onCreateScheduleClick = {
                                    navController.navigate(ScreenRoutes.CREATE_SCHEDULE)
                                },
                                onToggleSchedule = { schedule, enabled ->
                                    viewModel.toggleScheduleEnabled(schedule, enabled)
                                },
                                onDeleteSchedule = { id ->
                                    viewModel.deleteSchedule(id)
                                },
                                onTestAlarm = { schedule ->
                                    viewModel.triggerTestAlarmNow(schedule)
                                },
                                onStartFromSchedule = { schedule ->
                                    val sub = subjects.firstOrNull { it.id == schedule.subjectId } ?: subjects.firstOrNull()
                                    viewModel.startActiveFocusSession(
                                        title = schedule.title,
                                        subject = sub,
                                        durationMinutes = schedule.durationMinutes,
                                        focusLevel = schedule.focusLevel,
                                        targetAppPackage = schedule.targetAppPackage,
                                        targetAppName = schedule.targetAppName
                                    )
                                    navController.navigate(ScreenRoutes.ACTIVE_STUDY)
                                },
                                onAddSubject = { name, color, weeklyMins ->
                                    viewModel.addSubject(name, color, weeklyMins)
                                },
                                onAddExam = { title, subName, days, notesText ->
                                    viewModel.saveExamCountdown(title, subName, days, notesText)
                                },
                                onDeleteExam = { exam ->
                                    viewModel.deleteExamCountdown(exam)
                                },
                                onNavigateToAppSelection = {
                                    viewModel.refreshInstalledApps()
                                    navController.navigate(ScreenRoutes.APP_SELECTION)
                                }
                            )
                        }

                        composable(ScreenRoutes.CREATE_SCHEDULE) {
                            CreateScheduleScreen(
                                subjects = subjects,
                                installedApps = installedApps,
                                onPreviewAlarmSound = { soundId ->
                                    viewModel.previewAlarmSound(soundId)
                                },
                                onSaveSchedule = { title, subject, dateEpochDay, sh, sm, eh, em, isDaily, repeatCsv, soundId, vibrate, preMins, pkg, appName, focusLvl, onError ->
                                    viewModel.validateAndSaveSchedule(
                                        title = title,
                                        subject = subject,
                                        dateEpochDay = dateEpochDay,
                                        startHour = sh,
                                        startMinute = sm,
                                        endHour = eh,
                                        endMinute = em,
                                        isDailyRepeat = isDaily,
                                        repeatDaysCsv = repeatCsv,
                                        alarmSoundId = soundId,
                                        vibrationEnabled = vibrate,
                                        preReminderMinutes = preMins,
                                        targetAppPackage = pkg,
                                        targetAppName = appName,
                                        focusLevel = focusLvl,
                                        onSuccess = { navController.popBackStack() },
                                        onValidationError = onError
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.APP_SELECTION) {
                            AppSelectionScreen(
                                installedApps = installedApps,
                                onToggleAppCategory = { appInfo, category, selected ->
                                    viewModel.toggleAppMonitoring(appInfo, category, selected)
                                },
                                onLaunchApp = { appInfo ->
                                    viewModel.launchStudyApp(appInfo.packageName, appInfo.appName)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.FOCUS_MODE) {
                            FocusModeScreen(
                                preferences = preferences,
                                monitoredApps = monitoredApps,
                                isKioskLocked = isKioskLocked,
                                onSelectFocusLevel = { level ->
                                    viewModel.updateSelectedFocusLevel(level)
                                },
                                onUpdateAccessibilityConsent = { granted ->
                                    viewModel.updateStrictAccessibilityConsent(granted)
                                },
                                onNavigateToAppSelection = {
                                    viewModel.refreshInstalledApps()
                                    navController.navigate(ScreenRoutes.APP_SELECTION)
                                },
                                onEnterKioskMode = { activity ->
                                    viewModel.enterDedicatedKioskLockTask(activity)
                                },
                                onExitKioskMode = { activity, pin ->
                                    viewModel.exitDedicatedKioskLockTask(activity, pin)
                                },
                                onStartFocusSessionNow = {
                                    viewModel.startActiveFocusSession(
                                        title = "Level ${preferences.selectedFocusLevel} Focus Session",
                                        subject = subjects.firstOrNull(),
                                        durationMinutes = 45,
                                        focusLevel = preferences.selectedFocusLevel
                                    )
                                    navController.navigate(ScreenRoutes.ACTIVE_STUDY)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.ACTIVE_STUDY) {
                            ActiveStudyScreen(
                                focusState = activeFocusState,
                                activeAmbientMusicId = preferences.activeAmbientMusicId,
                                onPauseResume = {
                                    if (activeFocusState.isPaused) {
                                        viewModel.resumeActiveFocusSession()
                                    } else {
                                        viewModel.pauseActiveFocusSession()
                                    }
                                },
                                onCompleteAndSave = {
                                    viewModel.completeOrStopActiveFocusSession(saveProgress = true)
                                    navController.popBackStack()
                                },
                                onDismissDistractionWarning = {
                                    viewModel.clearDistractionWarning()
                                },
                                onOpenTargetStudyApp = { pkg, name ->
                                    viewModel.launchStudyApp(pkg, name)
                                },
                                onSelectAmbientMusic = { option ->
                                    viewModel.setAmbientMusic(option)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.POMODORO) {
                            PomodoroScreen(
                                pomodoroState = pomodoroState,
                                presets = viewModel.pomodoroPresets,
                                subjects = subjects,
                                todayMinutesStudied = analytics.todayMinutes,
                                onSelectPreset = { studyMins, breakMins ->
                                    viewModel.selectPomodoroPreset(studyMins, breakMins)
                                },
                                onSelectSubject = { sub ->
                                    viewModel.selectPomodoroSubject(sub)
                                },
                                onToggleStartPause = {
                                    viewModel.togglePomodoroRunning()
                                },
                                onReset = {
                                    viewModel.resetPomodoro()
                                },
                                onSkipBreak = {
                                    viewModel.skipPomodoroBreak()
                                },
                                onOpenBreakScreen = {
                                    viewModel.switchToPomodoroBreakNow()
                                    navController.navigate(ScreenRoutes.BREAK)
                                }
                            )
                        }

                        composable(ScreenRoutes.BREAK) {
                            BreakScreen(
                                pomodoroState = pomodoroState,
                                onSkipBreakAndReturn = {
                                    viewModel.skipPomodoroBreak()
                                    navController.popBackStack()
                                },
                                onToggleBreakTimer = {
                                    viewModel.togglePomodoroRunning()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.STUDY_ANALYTICS) {
                            StudyAnalyticsScreen(
                                analytics = analytics,
                                onNavigateToAchievements = {
                                    navController.navigate(ScreenRoutes.ACHIEVEMENTS)
                                },
                                onNavigateToHistory = {
                                    navController.navigate(ScreenRoutes.STUDY_HISTORY)
                                },
                                onGenerateReportText = {
                                    viewModel.buildShareableReportText()
                                }
                            )
                        }

                        composable(ScreenRoutes.ACHIEVEMENTS) {
                            AchievementsScreen(
                                achievements = achievements,
                                analytics = analytics,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.STUDY_HISTORY) {
                            StudyHistoryScreen(
                                sessions = sessions,
                                notes = notes,
                                onAddNote = { title, content, subjectName ->
                                    viewModel.saveStudyNote(title, content, subjectName, isPinned = false)
                                },
                                onDeleteNote = { note ->
                                    viewModel.deleteStudyNote(note)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ScreenRoutes.SETTINGS) {
                            SettingsScreen(
                                preferences = preferences,
                                onUpdateDarkMode = { mode -> viewModel.updateDarkMode(mode) },
                                onUpdateDailyTarget = { mins -> viewModel.updateDailyTarget(mins) },
                                onUpdateDefaultAlarmSound = { id -> viewModel.updateDefaultAlarmSound(id) },
                                onUpdateVibration = { enabled -> viewModel.updateVibrationEnabled(enabled) },
                                onUpdateBreakReminders = { enabled -> viewModel.updateBreakReminders(enabled) },
                                onUpdatePreSessionReminder = { enabled -> viewModel.updatePreSessionReminder(enabled) },
                                onBackupData = { viewModel.backupDataLocally() },
                                onRestoreData = { viewModel.restoreDataLocally() },
                                onGenerateReportText = { viewModel.buildShareableReportText() },
                                onOpenPermissionSetup = {
                                    navController.navigate(ScreenRoutes.PERMISSION_SETUP)
                                },
                                onOpenAboutScreen = {
                                    navController.navigate(ScreenRoutes.ABOUT)
                                }
                            )
                        }

                        composable(ScreenRoutes.ABOUT) {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
