package com.studyfocuspro.presentation.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.TopScreenHeader
import com.studyfocuspro.utils.PermissionHelper
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onboardingCompleted: Boolean,
    onNavigateNext: (Boolean) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LaunchedEffect(onboardingCompleted) {
        delay(1100L)
        onNavigateNext(onboardingCompleted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.study_focus_icon),
                contentDescription = "Study Focus Pro Logo",
                modifier = Modifier
                    .size(136.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "STUDY FOCUS PRO",
                style = MaterialTheme.typography.headlineLarge,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Smart Study Alarms • Strict Focus Guard • Deep Analytics",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    initialName: String,
    initialDailyTarget: Int,
    onContinueToPermissions: (String, Int) -> Unit
) {
    var studentName by remember { mutableStateOf(initialName) }
    var targetSlider by remember { mutableFloatStateOf(initialDailyTarget.toFloat()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Image(
            painter = painterResource(id = R.drawable.img_study_hero_1794885300736),
            contentDescription = "Study Focus Workspace Illustration",
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Master Your Academic Focus",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Schedule conflict-free study blocks, launch your study apps directly from smart alarms, and guard against distractions with transparent privacy controls.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.45f)) {
            Text(
                text = "Personalize Your Study Profile",
                style = MaterialTheme.typography.titleLarge,
                color = ElectricCyan
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = studentName,
                onValueChange = { studentName = it },
                label = { Text("Your Name or Scholar Handle") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Study Target",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${targetSlider.toInt()} mins (${String.format("%.1f", targetSlider / 60f)} hrs)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = targetSlider,
                onValueChange = { targetSlider = it },
                valueRange = 60f..480f,
                steps = 13,
                modifier = Modifier.testTag("onboarding_target_slider")
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                onContinueToPermissions(studentName, targetSlider.toInt())
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("onboarding_continue_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
        ) {
            Text(
                text = "Configure Smart Permissions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Composable
fun PermissionSetupScreen(
    onFinishSetup: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    var refreshTrigger by remember { mutableIntStateOf(0) }

    val notifGranted = remember(refreshTrigger) { PermissionHelper.hasNotificationPermission(context) }
    val exactAlarmGranted = remember(refreshTrigger) { PermissionHelper.canScheduleExactAlarms(context) }
    val usageStatsGranted = remember(refreshTrigger) { PermissionHelper.hasUsageStatsPermission(context) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshTrigger++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Permissions & Privacy",
            subtitle = "Requested only when needed • Zero hidden tracking",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PermissionExplanationCard(
                icon = Icons.Default.NotificationsActive,
                title = "1. Study Alarm & Timer Notifications",
                whyNeeded = "Required to display high-priority study session reminders, START STUDY / SNOOZE actions, and live Pomodoro countdowns.",
                isGranted = notifGranted,
                buttonText = if (notifGranted) "Granted" else "Grant Notification Access",
                testTag = "perm_notifications_btn",
                onActionClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        PermissionHelper.openNotificationSettings(context)
                        refreshTrigger++
                    }
                }
            )

            PermissionExplanationCard(
                icon = Icons.Default.Alarm,
                title = "2. Exact Study Alarm Scheduling",
                whyNeeded = "Ensures your scheduled study sessions and pre-session reminders trigger at the exact minute you configured.",
                isGranted = exactAlarmGranted,
                buttonText = if (exactAlarmGranted) "Exact Alarms Ready" else "Open Exact Alarm Settings",
                testTag = "perm_exact_alarm_btn",
                onActionClick = {
                    PermissionHelper.openExactAlarmSettings(context)
                    refreshTrigger++
                }
            )

            PermissionExplanationCard(
                icon = Icons.Default.QueryStats,
                title = "3. Usage Access (Level 2 Strict Focus)",
                whyNeeded = "Optional special access used only during active Level 2 Strict Focus sessions to detect if you switch to a user-selected distracting app.",
                isGranted = usageStatsGranted,
                buttonText = if (usageStatsGranted) "Usage Access Enabled" else "Open Usage Access Settings",
                testTag = "perm_usage_access_btn",
                onActionClick = {
                    PermissionHelper.openUsageAccessSettings(context)
                    refreshTrigger++
                }
            )

            GlassCard(accentBorderColor = ElectricBlue.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privacy Guarantee",
                        tint = ElectricCyan
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Android Security & Play Policy Commitment",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "All permissions are optional and can be managed anytime in Settings. If Exact Alarms or Usage Access are declined, Study Focus Pro gracefully falls back to standard window alarms and Level 1 Normal Focus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { refreshTrigger++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Refresh Status")
                }
                Button(
                    onClick = onFinishSetup,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("finish_permission_setup_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                ) {
                    Text(
                        text = "Enter Dashboard",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionExplanationCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    whyNeeded: String,
    isGranted: Boolean,
    buttonText: String,
    testTag: String,
    onActionClick: () -> Unit
) {
    GlassCard(
        accentBorderColor = if (isGranted) EmeraldSuccess.copy(alpha = 0.55f) else ElectricBlue.copy(alpha = 0.45f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isGranted) EmeraldSuccess.copy(alpha = 0.16f)
                            else ElectricCyan.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGranted) Icons.Default.CheckCircle else icon,
                        contentDescription = title,
                        tint = if (isGranted) EmeraldSuccess else ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isGranted) EmeraldSuccess.copy(alpha = 0.18f) else ElectricBlue.copy(alpha = 0.18f)
            ) {
                Text(
                    text = if (isGranted) "ACTIVE" else "OPTIONAL",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isGranted) EmeraldSuccess else ElectricCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = whyNeeded,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onActionClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(testTag),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = buttonText)
        }
    }
}
