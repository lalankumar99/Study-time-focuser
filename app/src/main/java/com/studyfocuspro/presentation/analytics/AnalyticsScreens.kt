package com.studyfocuspro.presentation.analytics

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.studyfocuspro.data.entity.AchievementEntity
import com.studyfocuspro.data.entity.StudyNoteEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.domain.model.AnalyticsSummary
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.MetricStatPill
import com.studyfocuspro.presentation.components.TopScreenHeader
import com.studyfocuspro.presentation.components.WeeklyStudyBarChart
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StudyAnalyticsScreen(
    analytics: AnalyticsSummary,
    onNavigateToAchievements: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onGenerateReportText: () -> String
) {
    val context = LocalContext.current
    val targetCompletionPercent = ((analytics.todayMinutes.toFloat() / analytics.dailyTargetMinutes.coerceAtLeast(1)) * 100)
        .toInt()
        .coerceIn(0, 100)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopScreenHeader(
            title = "Study Analytics & Insights",
            subtitle = "Persistent Room metrics, streaks & subject telemetry",
            trailingAction = {
                IconButton(
                    onClick = {
                        val report = onGenerateReportText()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Study Focus Pro - Analytics Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Study Report"))
                    },
                    modifier = Modifier.testTag("export_study_report_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Export Study Report", tint = ElectricCyan)
                }
            }
        )

        // Daily, Weekly, Monthly Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricStatPill(
                icon = Icons.Default.Timer,
                label = "Daily Time",
                value = "${analytics.todayMinutes}m",
                accentColor = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
            MetricStatPill(
                icon = Icons.Default.CalendarMonth,
                label = "Weekly Time",
                value = "${analytics.weeklyMinutes}m",
                accentColor = ElectricBlue,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricStatPill(
                icon = Icons.Default.CalendarMonth,
                label = "Monthly Time",
                value = "${analytics.monthlyMinutes}m",
                accentColor = NeonViolet,
                modifier = Modifier.weight(1f)
            )
            MetricStatPill(
                icon = Icons.Default.LocalFireDepartment,
                label = "Study Streak",
                value = "${analytics.currentStreakDays}d",
                accentColor = AmberWarning,
                modifier = Modifier.weight(1f)
            )
        }

        // Daily Target Completion & Sessions Status
        GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Target Completion", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$targetCompletionPercent% (${analytics.todayMinutes}/${analytics.dailyTargetMinutes}m)",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = ElectricCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { targetCompletionPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = EmeraldSuccess
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Completed Sessions: ${analytics.completedSessionsCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldSuccess
                )
                Text(
                    text = "Missed Sessions: ${analytics.missedSessionsCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (analytics.missedSessionsCount > 0) CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Weekly Progress Chart
        GlassCard {
            Text("7-Day Study Trajectory", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            WeeklyStudyBarChart(points = analytics.weeklyChart)
        }

        // Subject-Wise Study Duration Breakdown
        GlassCard {
            Text("Subject-Wise Study Duration", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            analytics.subjectBreakdowns.forEach { item ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.colorHex))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.subjectName, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${item.minutes}m (${(item.percentage * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { item.percentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(item.colorHex)
                    )
                }
            }
        }

        // Navigation buttons to Gamification Achievements & Full Study History
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onNavigateToAchievements,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberWarning)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Achievements")
            }
            OutlinedButton(
                onClick = onNavigateToHistory,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("History & Notes")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AchievementsScreen(
    achievements: List<AchievementEntity>,
    analytics: AnalyticsSummary,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Educational Milestones",
            subtitle = "Streaks, Focus Points & Milestone Badges",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(accentBorderColor = AmberWarning.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${analytics.totalFocusPoints} Focus Points",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AmberWarning
                            )
                            Text(
                                text = "Current Streak: ${analytics.currentStreakDays} days • Best: ${analytics.bestStreakDays} days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
            }

            items(achievements, key = { it.id }) { badge ->
                val ratio = (badge.currentProgress.toFloat() / badge.requiredPointsOrCount.coerceAtLeast(1).toFloat())
                    .coerceIn(0f, 1f)
                GlassCard(
                    accentBorderColor = if (badge.isUnlocked) EmeraldSuccess.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (badge.isUnlocked) Icons.Default.CheckCircle else Icons.Default.Star,
                                contentDescription = null,
                                tint = if (badge.isUnlocked) EmeraldSuccess else ElectricCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (badge.isUnlocked) EmeraldSuccess.copy(alpha = 0.18f) else ElectricBlue.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (badge.isUnlocked) "UNLOCKED" else badge.badgeCategory,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (badge.isUnlocked) EmeraldSuccess else ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (badge.isUnlocked) EmeraldSuccess else ElectricCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Progress: ${badge.currentProgress} / ${badge.requiredPointsOrCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun StudyHistoryScreen(
    sessions: List<StudySessionEntity>,
    notes: List<StudyNoteEntity>,
    onAddNote: (String, String, String) -> Unit,
    onDeleteNote: (StudyNoteEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteSubject by remember { mutableStateOf("Algorithms & Data Structures") }

    val formatter = remember { DateTimeFormatter.ofPattern("MMM d, HH:mm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Study History & Notes",
            subtitle = "Complete session archive & revision notes",
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Session Log (${sessions.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Study Notes (${notes.size})") }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sessions, key = { it.id }) { ses ->
                    val dateStr = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(ses.endTimeMillis),
                        ZoneId.systemDefault()
                    ).format(formatter)

                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ses.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${ses.subjectName} • $dateStr",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Mode: ${ses.sessionType} (Level ${ses.focusLevel}) • ${ses.status}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSuccess
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${ses.actualMinutes}m",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = "+${ses.focusPointsEarned} pts",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberWarning
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.45f)) {
                        Text("Create Study Note", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Note Heading") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteSubject,
                            onValueChange = { noteSubject = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteContent,
                            onValueChange = { noteContent = it },
                            label = { Text("Key Formulas, Concepts or Summary...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (noteTitle.isNotBlank()) {
                                    onAddNote(noteTitle, noteContent, noteSubject)
                                    noteTitle = ""
                                    noteContent = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Study Note")
                        }
                    }
                }

                items(notes, key = { it.id }) { note ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = note.subjectName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            IconButton(onClick = { onDeleteNote(note) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete note", tint = CoralAlert)
                            }
                        }
                    }
                }
            }
        }
    }
}
