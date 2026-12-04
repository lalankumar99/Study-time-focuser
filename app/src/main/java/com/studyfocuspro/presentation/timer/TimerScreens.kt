package com.studyfocuspro.presentation.timer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.studyfocuspro.data.entity.SubjectEntity
import com.studyfocuspro.presentation.PomodoroPreset
import com.studyfocuspro.presentation.PomodoroUiState
import com.studyfocuspro.presentation.components.AnimatedCircularFocusRing
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.TopScreenHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PomodoroScreen(
    pomodoroState: PomodoroUiState,
    presets: List<PomodoroPreset>,
    subjects: List<SubjectEntity>,
    todayMinutesStudied: Int,
    onSelectPreset: (Int, Int) -> Unit,
    onSelectSubject: (SubjectEntity) -> Unit,
    onToggleStartPause: () -> Unit,
    onReset: () -> Unit,
    onSkipBreak: () -> Unit,
    onOpenBreakScreen: () -> Unit
) {
    var showCustomSliders by remember { mutableStateOf(false) }
    var customStudyMins by remember { mutableFloatStateOf(pomodoroState.studyMinutes.toFloat()) }
    var customBreakMins by remember { mutableFloatStateOf(pomodoroState.breakMinutes.toFloat()) }

    val progress = 1f - (pomodoroState.remainingSeconds.toFloat() / pomodoroState.totalSeconds.coerceAtLeast(1).toFloat())
    val mins = pomodoroState.remainingSeconds / 60
    val secs = pomodoroState.remainingSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopScreenHeader(
            title = "Pomodoro Focus Studio",
            subtitle = "Structured interval sprints & recovery breaks"
        )

        // Preset Selector Chips (25/5, 50/10, 90/15, Custom)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            presets.forEach { preset ->
                val selected = !showCustomSliders &&
                    pomodoroState.studyMinutes == preset.studyMinutes &&
                    pomodoroState.breakMinutes == preset.breakMinutes
                FilterChip(
                    selected = selected,
                    onClick = {
                        showCustomSliders = false
                        onSelectPreset(preset.studyMinutes, preset.breakMinutes)
                    },
                    label = { Text(preset.label) },
                    modifier = Modifier.testTag("pomodoro_preset_${preset.studyMinutes}")
                )
            }
            FilterChip(
                selected = showCustomSliders,
                onClick = { showCustomSliders = !showCustomSliders },
                label = { Text("Custom Timer") },
                modifier = Modifier.testTag("pomodoro_preset_custom")
            )
        }

        if (showCustomSliders) {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Text(
                    text = "Custom Study: ${customStudyMins.toInt()} mins • Break: ${customBreakMins.toInt()} mins",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan
                )
                Slider(
                    value = customStudyMins,
                    onValueChange = {
                        customStudyMins = it
                        onSelectPreset(customStudyMins.toInt(), customBreakMins.toInt())
                    },
                    valueRange = 10f..120f
                )
                Slider(
                    value = customBreakMins,
                    onValueChange = {
                        customBreakMins = it
                        onSelectPreset(customStudyMins.toInt(), customBreakMins.toInt())
                    },
                    valueRange = 5f..30f
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        AnimatedCircularFocusRing(
            progress = progress,
            centerTimeText = timeText,
            subtitleText = if (pomodoroState.isBreakPhase) "RECOVERY BREAK" else "STUDY SPRINT",
            ringSize = 236.dp,
            accentColor = if (pomodoroState.isBreakPhase) EmeraldSuccess else ElectricCyan
        )

        Spacer(modifier = Modifier.height(18.dp))
        // Controls: Start/Pause/Resume, Reset, Skip Break / Enter Break Screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onToggleStartPause,
                modifier = Modifier
                    .weight(1.3f)
                    .height(52.dp)
                    .testTag("pomodoro_start_pause_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (pomodoroState.isRunning) ElectricBlue else ElectricCyan
                )
            ) {
                Icon(
                    imageVector = if (pomodoroState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (pomodoroState.isRunning) Color.White else Color(0xFF001F29)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        pomodoroState.isRunning -> "Pause"
                        pomodoroState.remainingSeconds < pomodoroState.totalSeconds -> "Resume"
                        else -> "Start"
                    },
                    color = if (pomodoroState.isRunning) Color.White else Color(0xFF001F29),
                    fontWeight = FontWeight.Bold
                )
            }

            FilledTonalButton(
                onClick = onReset,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("pomodoro_reset_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSkipBreak,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pomodoro_skip_break_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Skip Break")
            }
            OutlinedButton(
                onClick = onOpenBreakScreen,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("pomodoro_break_screen_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Coffee, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Break Lounge")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Subject Tag & Daily Pomodoro Statistics
        GlassCard {
            Text("Active Subject for Pomodoro:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.forEach { sub ->
                    FilterChip(
                        selected = pomodoroState.selectedSubjectName == sub.name,
                        onClick = { onSelectSubject(sub) },
                        label = { Text(sub.name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pomodoros Completed Today: ${pomodoroState.completedPomodorosToday}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldSuccess
                )
                Text(
                    text = "Total Today: ${todayMinutesStudied}m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricCyan
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BreakScreen(
    pomodoroState: PomodoroUiState,
    onSkipBreakAndReturn: () -> Unit,
    onToggleBreakTimer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val mins = pomodoroState.remainingSeconds / 60
    val secs = pomodoroState.remainingSeconds % 60
    val formatted = String.format("%02d:%02d", mins, secs)
    val progress = 1f - (pomodoroState.remainingSeconds.toFloat() / pomodoroState.totalSeconds.coerceAtLeast(1).toFloat())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopScreenHeader(
            title = "Cognitive Recovery Break",
            subtitle = "Rest your eyes, hydrate & consolidate memory",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))
        AnimatedCircularFocusRing(
            progress = progress,
            centerTimeText = formatted,
            subtitleText = "RECOVERY MODE",
            ringSize = 230.dp,
            accentColor = EmeraldSuccess
        )

        Spacer(modifier = Modifier.height(20.dp))
        GlassCard(accentBorderColor = EmeraldSuccess.copy(alpha = 0.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Spa, contentDescription = null, tint = EmeraldSuccess)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Science-Backed Micro-Break Checklist",
                    style = MaterialTheme.typography.titleLarge,
                    color = EmeraldSuccess
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "1. 20-20-20 Eye Rule: Look at an object 20 feet away for 20 seconds.\n" +
                    "2. Hydration: Drink a glass of water to maintain prefrontal cortex alertness.\n" +
                    "3. Posture Reset: Roll your shoulders back and stand up away from screens.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalButton(
                onClick = onToggleBreakTimer,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (pomodoroState.isRunning) "Pause Break" else "Start Break")
            }
            Button(
                onClick = onSkipBreakAndReturn,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("break_screen_skip_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
            ) {
                Text(
                    text = "Skip Break • Study",
                    color = Color(0xFF001F29),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
