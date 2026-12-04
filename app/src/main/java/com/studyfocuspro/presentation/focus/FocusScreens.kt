package com.studyfocuspro.presentation.focus

import android.app.Activity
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.domain.model.AmbientMusicOption
import com.studyfocuspro.domain.model.FocusLevel
import com.studyfocuspro.domain.model.UserPreferencesState
import com.studyfocuspro.presentation.components.AnimatedCircularFocusRing
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.TopScreenHeader
import com.studyfocuspro.service.focus.ActiveFocusState
import com.studyfocuspro.utils.PermissionHelper

@Composable
fun FocusModeScreen(
    preferences: UserPreferencesState,
    monitoredApps: List<MonitoredAppEntity>,
    isKioskLocked: Boolean,
    onSelectFocusLevel: (Int) -> Unit,
    onUpdateAccessibilityConsent: (Boolean) -> Unit,
    onNavigateToAppSelection: () -> Unit,
    onEnterKioskMode: (Activity) -> Unit,
    onExitKioskMode: (Activity, String) -> Boolean,
    onStartFocusSessionNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val activity = context as? Activity
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }
    var showKioskExitDialog by remember { mutableStateOf(false) }
    var enteredExitPin by remember { mutableStateOf("") }

    val usageGranted = PermissionHelper.hasUsageStatsPermission(context)
    val accessibilityEnabled = PermissionHelper.isAccessibilityServiceEnabled(context)
    val isDeviceOwner = PermissionHelper.isDeviceOwnerApp(context)

    val studyApps = monitoredApps.filter { it.category == "STUDY_TOOL" }
    val distractingApps = monitoredApps.filter { it.category == "DISTRACTING" }

    if (showAccessibilityDisclosure) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            icon = { Icon(Icons.Default.Security, contentDescription = null, tint = ElectricCyan) },
            title = { Text("Explicit Accessibility Disclosure") },
            text = {
                Text(
                    "Study Focus Pro offers an optional Accessibility Service strictly for Level 2 Strict Focus Mode.\n\n" +
                        "• What it does: Detects foreground window package changes during an active Level 2 study session to warn you when a user-selected distracting app is opened.\n" +
                        "• What it NEVER does: It never reads screen text, passwords, keystrokes, or personal messages, and never transmits any data off your device.\n\n" +
                        "Do you consent to enabling this optional focus guard?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateAccessibilityConsent(true)
                        showAccessibilityDisclosure = false
                        PermissionHelper.openAccessibilitySettings(context)
                    }
                ) {
                    Text("I Consent • Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDisclosure = false }) {
                    Text("Decline")
                }
            }
        )
    }

    if (showKioskExitDialog && activity != null) {
        AlertDialog(
            onDismissRequest = { showKioskExitDialog = false },
            icon = { Icon(Icons.Default.LockOpen, contentDescription = null, tint = AmberWarning) },
            title = { Text("Administrator Kiosk Exit") },
            text = {
                Column {
                    Text("Enter the 4-digit Administrator PIN (default: ${preferences.kioskExitPin}) to exit Lock Task Mode safely:")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = enteredExitPin,
                        onValueChange = { enteredExitPin = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("4-Digit PIN") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onExitKioskMode(activity, enteredExitPin)) {
                            enteredExitPin = ""
                            showKioskExitDialog = false
                        }
                    }
                ) {
                    Text("Unlock & Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKioskExitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Advanced Focus Mode",
            subtitle = "3-Tier Focus Architecture & Kiosk Controls",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Level 1 Card
            val isLevel1 = preferences.selectedFocusLevel == 1
            GlassCard(
                accentBorderColor = if (isLevel1) ElectricCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                onClick = { onSelectFocusLevel(1) }
            ) {
                FocusLevelHeader(
                    level = FocusLevel.NORMAL,
                    isSelected = isLevel1
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Study countdown timer & session tracking\n• Smart alarm & pre-session notifications\n• Zero special permissions required",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Level 2 Card (Strict Focus)
            val isLevel2 = preferences.selectedFocusLevel == 2
            GlassCard(
                accentBorderColor = if (isLevel2) ElectricCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                onClick = { onSelectFocusLevel(2) }
            ) {
                FocusLevelHeader(
                    level = FocusLevel.STRICT,
                    isSelected = isLevel2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Monitors ${distractingApps.size} user-selected distracting apps during active sessions and displays a Return-to-Study alert if you switch away.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onNavigateToAppSelection,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Distracting Apps (${distractingApps.size})")
                    }
                    OutlinedButton(
                        onClick = { PermissionHelper.openUsageAccessSettings(context) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (usageGranted) "Usage Access: ON" else "Grant Usage Access")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Optional Accessibility Instant Detection",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (preferences.strictAccessibilityConsentGranted && accessibilityEnabled)
                                "Explicit consent granted & service active"
                            else "Requires explicit consent disclosure",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.strictAccessibilityConsentGranted,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                showAccessibilityDisclosure = true
                            } else {
                                onUpdateAccessibilityConsent(false)
                            }
                        }
                    )
                }
            }

            // Level 3 Card (Dedicated Device Kiosk Mode)
            val isLevel3 = preferences.selectedFocusLevel == 3
            GlassCard(
                accentBorderColor = if (isLevel3) AmberWarning else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                onClick = { onSelectFocusLevel(3) }
            ) {
                FocusLevelHeader(
                    level = FocusLevel.KIOSK,
                    isSelected = isLevel3
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Intended for dedicated study tablets or administrator-managed devices. Uses Android Lock Task Mode (DevicePolicyManager) to allowlist ${studyApps.size} approved study applications while never blocking emergency calls or legitimate device recovery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Dedicated Device Owner Provisioning (Optional ADB):",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberWarning
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "adb shell dpm set-device-owner ${context.packageName}/com.studyfocuspro.receiver.StudyDeviceAdminReceiver",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = ElectricCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Device Owner Status: ${if (isDeviceOwner) "Verified Device Owner" else "Standard Mode (Uses Screen Pinning)"}\nSafe Administrator Exit PIN: ${preferences.kioskExitPin}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (activity != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onEnterKioskMode(activity) },
                            enabled = !isKioskLocked,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Lock Task", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showKioskExitDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Admin Exit")
                        }
                    }
                }
            }

            Button(
                onClick = onStartFocusSessionNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("launch_active_study_screen_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF001F29))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Launch Active Focus Session (Level ${preferences.selectedFocusLevel})",
                    color = Color(0xFF001F29),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FocusLevelHeader(
    level: FocusLevel,
    isSelected: Boolean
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
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Shield,
                contentDescription = null,
                tint = if (isSelected) EmeraldSuccess else ElectricCyan
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = level.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (isSelected) {
            Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldSuccess.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "SELECTED",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveStudyScreen(
    focusState: ActiveFocusState,
    activeAmbientMusicId: String,
    onPauseResume: () -> Unit,
    onCompleteAndSave: () -> Unit,
    onDismissDistractionWarning: () -> Unit,
    onOpenTargetStudyApp: (String, String) -> Unit,
    onSelectAmbientMusic: (AmbientMusicOption) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val total = focusState.totalSeconds.coerceAtLeast(1)
    val remaining = focusState.remainingSeconds
    val progress = 1f - (remaining.toFloat() / total.toFloat())
    val mins = remaining / 60
    val secs = remaining % 60
    val formattedRemaining = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopScreenHeader(
            title = "Active Study Session",
            subtitle = "${focusState.subjectName} • Level ${focusState.focusLevel} Guard",
            onBack = onBack
        )

        // Distraction Warning Banner if Level 2 detected a distracting app switch
        if (focusState.lastDetectedDistractingApp != null) {
            GlassCard(accentBorderColor = CoralAlert) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CoralAlert)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Focus Guard Warning (#${focusState.distractionWarningCount})",
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralAlert
                        )
                        Text(
                            text = "Detected switch to ${focusState.lastDetectedDistractingApp}. Stay committed to ${focusState.sessionTitle}!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDismissDistractionWarning,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("I'm Back • Resume Deep Study", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = focusState.sessionTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(20.dp))

        AnimatedCircularFocusRing(
            progress = progress,
            centerTimeText = formattedRemaining,
            subtitleText = if (focusState.isPaused) "PAUSED" else "FOCUSING",
            ringSize = 248.dp,
            accentColor = ElectricCyan
        )

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalButton(
                onClick = onPauseResume,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("active_study_pause_resume_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (focusState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (focusState.isPaused) "Resume" else "Pause")
            }

            Button(
                onClick = onCompleteAndSave,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("active_study_finish_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
            ) {
                Icon(Icons.Default.Stop, contentDescription = null, tint = Color(0xFF00210E))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Finish & Log", color = Color(0xFF00210E), fontWeight = FontWeight.Bold)
            }
        }

        if (focusState.targetAppPackage.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { onOpenTargetStudyApp(focusState.targetAppPackage, focusState.targetAppName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Apps, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Target Study App: ${focusState.targetAppName}")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Focus Music & Acoustic Masking", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "User-controlled synthesized ambient audio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AmbientMusicOption.entries.forEach { option ->
                    FilterChip(
                        selected = activeAmbientMusicId == option.id,
                        onClick = { onSelectAmbientMusic(option) },
                        label = { Text(option.title) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
