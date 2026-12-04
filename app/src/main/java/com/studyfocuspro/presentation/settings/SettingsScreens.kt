package com.studyfocuspro.presentation.settings

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.studyfocuspro.domain.model.AlarmSoundOption
import com.studyfocuspro.domain.model.UserPreferencesState
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.TopScreenHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferencesState,
    onUpdateDarkMode: (String) -> Unit,
    onUpdateDailyTarget: (Int) -> Unit,
    onUpdateDefaultAlarmSound: (String) -> Unit,
    onUpdateVibration: (Boolean) -> Unit,
    onUpdateBreakReminders: (Boolean) -> Unit,
    onUpdatePreSessionReminder: (Boolean) -> Unit,
    onBackupData: () -> Unit,
    onRestoreData: () -> Unit,
    onGenerateReportText: () -> String,
    onOpenPermissionSetup: () -> Unit,
    onOpenAboutScreen: () -> Unit
) {
    val context = LocalContext.current
    var targetMinutesSlider by remember(preferences.dailyTargetMinutes) {
        mutableFloatStateOf(preferences.dailyTargetMinutes.toFloat())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopScreenHeader(
            title = "Settings & Data Vault",
            subtitle = "Theme, Alarms, Backup/Restore & Privacy"
        )

        // 1. Appearance (Dark Mode / Light Mode / System)
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Theme & Appearance", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DARK" to "Deep Navy Dark", "LIGHT" to "Crisp Light", "SYSTEM" to "System Auto").forEach { (mode, label) ->
                    FilterChip(
                        selected = preferences.darkModeMode == mode,
                        onClick = { onUpdateDarkMode(mode) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("theme_mode_$mode")
                    )
                }
            }
        }

        // 2. Daily Study Target Goal
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Daily Study Target", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${targetMinutesSlider.toInt()} mins",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = JetBrainsMonoFamily,
                    color = ElectricCyan
                )
            }
            Slider(
                value = targetMinutesSlider,
                onValueChange = { targetMinutesSlider = it },
                onValueChangeFinished = { onUpdateDailyTarget(targetMinutesSlider.toInt()) },
                valueRange = 30f..480f,
                steps = 14
            )
        }

        // 3. Notification & Smart Alarm Preferences
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Notification & Alarm Defaults", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Default Alarm Tone (Tap to preview):", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlarmSoundOption.entries.forEach { sound ->
                    FilterChip(
                        selected = preferences.defaultAlarmSoundId == sound.id,
                        onClick = { onUpdateDefaultAlarmSound(sound.id) },
                        label = { Text(sound.label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            SettingToggleRow(
                label = "Alarm & Timer Haptic Vibration",
                checked = preferences.vibrationEnabled,
                onCheckedChange = onUpdateVibration
            )
            SettingToggleRow(
                label = "Pomodoro & Study Break Reminders",
                checked = preferences.breakRemindersEnabled,
                onCheckedChange = onUpdateBreakReminders
            )
            SettingToggleRow(
                label = "Pre-Session Preparation Reminders",
                checked = preferences.preSessionReminderEnabled,
                onCheckedChange = onUpdatePreSessionReminder
            )
        }

        // 4. Offline Data Backup, Restore & Export Report
        GlassCard(accentBorderColor = EmeraldSuccess.copy(alpha = 0.45f)) {
            Text(
                text = "Offline Data Backup & Report Export",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldSuccess
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "100% offline Room Database storage. Backup or restore your schedules and study notes locally, or export a formatted study report.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onBackupData,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_backup_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Backup JSON")
                }
                FilledTonalButton(
                    onClick = onRestoreData,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_restore_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore JSON")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    val report = onGenerateReportText()
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Study Focus Pro Report")
                        putExtra(Intent.EXTRA_TEXT, report)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Study Report"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export & Share Study Report")
            }
        }

        // 5. Privacy, Permissions & About
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPermissionSetup,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Permissions")
            }
            OutlinedButton(
                onClick = onOpenAboutScreen,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("open_about_screen_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = ElectricBlue)
                Spacer(modifier = Modifier.width(6.dp))
                Text("About Pro")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TopScreenHeader(
            title = "About Study Focus Pro",
            subtitle = "Version 1.0 • Native Kotlin & Jetpack Compose",
            onBack = onBack
        )

        GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.study_focus_icon),
                    contentDescription = "Study Focus Pro App Icon",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Study Focus Pro",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ElectricCyan
                    )
                    Text(
                        text = "Smart Study Time Focuser & Analytics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Architecture & Engineering",
                    style = MaterialTheme.typography.titleLarge,
                    color = ElectricCyan
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Study Focus Pro is built with native Kotlin, Jetpack Compose Material 3, MVVM + Clean Architecture, Room Database, Preferences DataStore, AlarmManager, and Android Lock Task Mode.",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        GlassCard {
            Text(
                text = "Security, Privacy & Play Policy Compliance",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldSuccess
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Zero Secret Monitoring: Usage Access and the optional Accessibility Service are only active during user-initiated Level 2 Strict Focus sessions after explicit consent.\n" +
                    "• Background Launch Compliance: Smart Alarms display high-priority notifications with START STUDY and SNOOZE actions rather than making intrusive lock-screen hijack claims.\n" +
                    "• Safe Dedicated Kiosk Mode: Level 3 Lock Task Mode is designed for dedicated study devices with an Administrator Exit PIN and never blocks emergency calls or device recovery.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
