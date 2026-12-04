package com.studyfocuspro.presentation.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.data.entity.SubjectEntity
import com.studyfocuspro.domain.model.AnalyticsSummary
import com.studyfocuspro.domain.model.UserPreferencesState
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.MetricStatPill
import com.studyfocuspro.presentation.components.WeeklyStudyBarChart
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    preferences: UserPreferencesState,
    analytics: AnalyticsSummary,
    schedules: List<StudyScheduleEntity>,
    recentSessions: List<StudySessionEntity>,
    exams: List<ExamCountdownEntity>,
    subjects: List<SubjectEntity>,
    onStartFocusClick: (StudyScheduleEntity?) -> Unit,
    onQuickTimerStart: (Int, SubjectEntity?) -> Unit,
    onTestAlarmClick: (StudyScheduleEntity?) -> Unit,
    onNavigateToCreateSchedule: () -> Unit,
    onNavigateToAppSelection: () -> Unit,
    onNavigateToFocusMode: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToPomodoro: () -> Unit
) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    val currentDateTime = remember(currentTimeMillis) {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(currentTimeMillis), ZoneId.systemDefault())
    }
    val dateFormatted = remember(currentDateTime.toLocalDate()) {
        currentDateTime.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))
    }
    val timeFormatted = remember(currentDateTime.second) {
        currentDateTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    }

    val nextSchedule = remember(schedules) {
        schedules.filter { it.isEnabled }
            .minByOrNull { it.startHour * 60 + it.startMinute }
    }

    val targetProgress = (analytics.todayMinutes.toFloat() / analytics.dailyTargetMinutes.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome Message & Live Date/Time Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.study_focus_icon),
                    contentDescription = "Study Focus Pro Icon",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome, ${preferences.studentName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dateFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 4.dp
            ) {
                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // 2. Hero Focus Action Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_study_hero_1794885300736),
                contentDescription = "Study Focus Command Center",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xEE070B19),
                                Color(0xBB0A1128),
                                Color(0x550A1128)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ElectricCyan.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "FOCUS LEVEL ${preferences.selectedFocusLevel} ACTIVE",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Today: ${analytics.todayMinutes} / ${analytics.dailyTargetMinutes} mins",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { targetProgress },
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = ElectricCyan,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onStartFocusClick(nextSchedule) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("dashboard_start_focus_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF001F29)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Start Focus",
                                color = Color(0xFF001F29),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilledTonalButton(
                            onClick = onNavigateToFocusMode,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("dashboard_focus_levels_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Focus Guard")
                        }
                    }
                }
            }
        }

        // 3. Key Metrics Grid (Today's Duration, Daily Target, Completed Sessions, Current Streak)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricStatPill(
                icon = Icons.Default.Timer,
                label = "Today's Study",
                value = "${analytics.todayMinutes}m",
                accentColor = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
            MetricStatPill(
                icon = Icons.Default.LocalFireDepartment,
                label = "Study Streak",
                value = "${analytics.currentStreakDays} Days",
                accentColor = AmberWarning,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricStatPill(
                icon = Icons.Default.CheckCircle,
                label = "Completed",
                value = "${analytics.completedSessionsCount} Sess",
                accentColor = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            MetricStatPill(
                icon = Icons.Default.Bolt,
                label = "Focus Points",
                value = "${analytics.totalFocusPoints} pts",
                accentColor = NeonViolet,
                modifier = Modifier.weight(1f)
            )
        }

        // 4. Quick Action Bar (App Selection, Achievements, History, New Schedule)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = onNavigateToCreateSchedule,
                label = { Text("New Schedule") },
                leadingIcon = {
                    Icon(Icons.Default.AddAlarm, contentDescription = null, tint = ElectricCyan)
                },
                modifier = Modifier.testTag("quick_chip_new_schedule")
            )
            AssistChip(
                onClick = onNavigateToAppSelection,
                label = { Text("Study Apps") },
                leadingIcon = {
                    Icon(Icons.Default.Apps, contentDescription = null, tint = ElectricBlue)
                },
                modifier = Modifier.testTag("quick_chip_study_apps")
            )
            AssistChip(
                onClick = onNavigateToAchievements,
                label = { Text("Achievements") },
                leadingIcon = {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberWarning)
                },
                modifier = Modifier.testTag("quick_chip_achievements")
            )
            AssistChip(
                onClick = onNavigateToHistory,
                label = { Text("History & Notes") },
                leadingIcon = {
                    Icon(Icons.Default.History, contentDescription = null, tint = EmeraldSuccess)
                },
                modifier = Modifier.testTag("quick_chip_history")
            )
        }

        // 5. Next Scheduled Session Card
        GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.5f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Next Scheduled Session",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                }
                TextButton(onClick = onNavigateToCreateSchedule) {
                    Text("+ Add Schedule")
                }
            }

            if (nextSchedule != null) {
                Text(
                    text = nextSchedule.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format(
                        "%s • %02d:%02d - %02d:%02d (%d mins)",
                        nextSchedule.subjectName,
                        nextSchedule.startHour,
                        nextSchedule.startMinute,
                        nextSchedule.endHour,
                        nextSchedule.endMinute,
                        nextSchedule.durationMinutes
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (nextSchedule.targetAppName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Target Study App: ${nextSchedule.targetAppName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onStartFocusClick(nextSchedule) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Launch Now")
                    }
                    FilledTonalButton(
                        onClick = { onTestAlarmClick(nextSchedule) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_smart_alarm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Alarm")
                    }
                }
            } else {
                Text(
                    text = "No active schedules yet. Tap '+ Add Schedule' to set up smart study alarms.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 6. Quick Study Timer Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Quick Study Timer",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Instant sprint or full Pomodoro mode",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onNavigateToPomodoro) {
                    Text("Open Pomodoro")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(15, 25, 45, 60).forEach { mins ->
                    FilledTonalButton(
                        onClick = { onQuickTimerStart(mins, subjects.firstOrNull()) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_timer_${mins}_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("${mins}m")
                    }
                }
            }
        }

        // 7. Weekly Progress Chart Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Progress Chart",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${analytics.weeklyMinutes} mins studied in the last 7 days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldSuccess.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "Goal ${analytics.dailyTargetMinutes}m/day",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            WeeklyStudyBarChart(points = analytics.weeklyChart)
        }

        // 8. Upcoming Exam Countdowns Preview
        if (exams.isNotEmpty()) {
            GlassCard(accentBorderColor = AmberWarning.copy(alpha = 0.4f)) {
                Text(
                    text = "Upcoming Exam Countdowns",
                    style = MaterialTheme.typography.titleLarge,
                    color = AmberWarning
                )
                Spacer(modifier = Modifier.height(8.dp))
                exams.take(2).forEach { exam ->
                    val daysLeft = TimeUnit.MILLISECONDS.toDays(
                        (exam.examTimestampMillis - currentTimeMillis).coerceAtLeast(0L)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exam.examTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = exam.subjectName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberWarning.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "$daysLeft days left",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberWarning,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 9. Recent Study History
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Study History",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onNavigateToHistory) {
                    Text("View All")
                }
            }
            recentSessions.take(4).forEach { session ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(session.subjectColorHex))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${session.subjectName} • ${session.sessionType}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${session.actualMinutes} mins",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = ElectricCyan
                        )
                        Text(
                            text = "+${session.focusPointsEarned} pts",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
