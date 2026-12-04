package com.studyfocuspro.presentation.scheduler

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.studyfocuspro.data.entity.ExamCountdownEntity
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.SubjectEntity
import com.studyfocuspro.domain.model.AlarmSoundOption
import com.studyfocuspro.domain.model.FocusLevel
import com.studyfocuspro.domain.model.InstalledAppInfo
import com.studyfocuspro.presentation.components.GlassCard
import com.studyfocuspro.presentation.components.TopScreenHeader
import java.time.LocalDate

@Composable
fun StudyScheduleScreen(
    schedules: List<StudyScheduleEntity>,
    exams: List<ExamCountdownEntity>,
    subjects: List<SubjectEntity>,
    onCreateScheduleClick: () -> Unit,
    onToggleSchedule: (StudyScheduleEntity, Boolean) -> Unit,
    onDeleteSchedule: (Long) -> Unit,
    onTestAlarm: (StudyScheduleEntity) -> Unit,
    onStartFromSchedule: (StudyScheduleEntity) -> Unit,
    onAddSubject: (String, Long, Int) -> Unit,
    onAddExam: (String, String, Int, String) -> Unit,
    onDeleteExam: (ExamCountdownEntity) -> Unit,
    onNavigateToAppSelection: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newSubjectName by remember { mutableStateOf("") }
    var newExamTitle by remember { mutableStateOf("") }
    var newExamDays by remember { mutableStateOf("14") }
    var newExamSyllabus by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onCreateScheduleClick,
                    containerColor = ElectricCyan,
                    contentColor = Color(0xFF001F29),
                    modifier = Modifier.testTag("fab_create_schedule")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Study Schedule")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TopScreenHeader(
                title = "Study Scheduler & Timetable",
                subtitle = "Conflict-checked smart alarms & exam planner",
                trailingAction = {
                    OutlinedButton(
                        onClick = onNavigateToAppSelection,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Target Apps")
                    }
                }
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Timetable (${schedules.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Subjects (${subjects.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Exams (${exams.size})") }
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (schedules.isEmpty()) {
                            item {
                                GlassCard {
                                    Text(
                                        text = "No Study Schedules Configured",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap the + button to create your first study block with automatic conflict checking, custom alarm tones, and study app auto-launch.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(schedules, key = { it.id }) { schedule ->
                                ScheduleItemCard(
                                    schedule = schedule,
                                    onToggle = { enabled -> onToggleSchedule(schedule, enabled) },
                                    onDelete = { onDeleteSchedule(schedule.id) },
                                    onTestAlarm = { onTestAlarm(schedule) },
                                    onStartNow = { onStartFromSchedule(schedule) }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GlassCard(accentBorderColor = ElectricCyan.copy(alpha = 0.45f)) {
                                Text(
                                    text = "Subject Manager",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newSubjectName,
                                    onValueChange = { newSubjectName = it },
                                    label = { Text("New Subject Title (e.g. Organic Chemistry)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (newSubjectName.isNotBlank()) {
                                            val palette = listOf(0xFF00E5FF, 0xFF2979FF, 0xFF7C4DFF, 0xFF00E676, 0xFFFFB300)
                                            val chosenColor = palette[subjects.size % palette.size]
                                            onAddSubject(newSubjectName, chosenColor, 300)
                                            newSubjectName = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Add Subject")
                                }
                            }
                        }
                        items(subjects, key = { it.id }) { sub ->
                            GlassCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color(sub.colorHex))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = sub.name,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "Weekly Goal: ${sub.targetWeeklyMinutes} mins",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GlassCard(accentBorderColor = AmberWarning.copy(alpha = 0.45f)) {
                                Text(
                                    text = "Add Exam Countdown",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AmberWarning
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newExamTitle,
                                    onValueChange = { newExamTitle = it },
                                    label = { Text("Exam Name (e.g. Finals: Operating Systems)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newExamDays,
                                    onValueChange = { newExamDays = it.filter { c -> c.isDigit() } },
                                    label = { Text("Days Until Exam") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newExamSyllabus,
                                    onValueChange = { newExamSyllabus = it },
                                    label = { Text("Key Topics / Syllabus Notes") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        val days = newExamDays.toIntOrNull() ?: 14
                                        val subName = subjects.firstOrNull()?.name ?: "General"
                                        if (newExamTitle.isNotBlank()) {
                                            onAddExam(newExamTitle, subName, days, newExamSyllabus)
                                            newExamTitle = ""
                                            newExamSyllabus = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Exam Countdown")
                                }
                            }
                        }
                        items(exams, key = { it.id }) { exam ->
                            val daysLeft = ((exam.examTimestampMillis - System.currentTimeMillis()) / 86_400_000L)
                                .coerceAtLeast(0L)
                            GlassCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exam.examTitle,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = exam.subjectName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ElectricCyan
                                        )
                                        if (exam.syllabusNotes.isNotBlank()) {
                                            Text(
                                                text = exam.syllabusNotes,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = AmberWarning.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "${daysLeft}d",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = AmberWarning,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteExam(exam) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Exam", tint = CoralAlert)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleItemCard(
    schedule: StudyScheduleEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onTestAlarm: () -> Unit,
    onStartNow: () -> Unit
) {
    val repeatText = when {
        schedule.isDailyRepeat -> "Every Day"
        schedule.repeatDaysCsv.isNotBlank() -> {
            val map = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
            schedule.repeatDaysCsv.split(",")
                .mapNotNull { it.trim().toIntOrNull()?.let { d -> map[d] } }
                .joinToString(", ")
        }
        else -> "Once (${LocalDate.ofEpochDay(schedule.dateEpochDay)})"
    }

    GlassCard(
        accentBorderColor = if (schedule.isEnabled) Color(schedule.subjectColorHex).copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(
                        "%02d:%02d - %02d:%02d (%d mins)",
                        schedule.startHour,
                        schedule.startMinute,
                        schedule.endHour,
                        schedule.endMinute,
                        schedule.durationMinutes
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = JetBrainsMonoFamily,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = schedule.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${schedule.subjectName} • $repeatText • Level ${schedule.focusLevel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (schedule.targetAppName.isNotBlank()) {
                    Text(
                        text = "Opens: ${schedule.targetAppName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess
                    )
                }
            }
            Switch(
                checked = schedule.isEnabled,
                onCheckedChange = onToggle
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onStartNow,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Start")
            }
            OutlinedButton(
                onClick = onTestAlarm,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ring")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete schedule", tint = CoralAlert)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateScheduleScreen(
    subjects: List<SubjectEntity>,
    installedApps: List<InstalledAppInfo>,
    onPreviewAlarmSound: (String) -> Unit,
    onSaveSchedule: (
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
        onError: (String) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val defaultSubject = subjects.firstOrNull() ?: SubjectEntity(
        id = 1L,
        name = "Algorithms & Data Structures",
        colorHex = 0xFF00E5FF
    )

    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(defaultSubject) }
    var startHour by remember { mutableIntStateOf(18) }
    var startMinute by remember { mutableIntStateOf(0) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var dateOffsetDays by remember { mutableLongStateOf(0L) }
    var isDailyRepeat by remember { mutableStateOf(false) }
    val selectedWeekdays = remember { mutableStateListOf(1, 2, 3, 4, 5) }
    var selectedSound by remember { mutableStateOf(AlarmSoundOption.CYBER_PULSE) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var preReminderMinutes by remember { mutableIntStateOf(10) }
    var selectedTargetApp by remember { mutableStateOf<InstalledAppInfo?>(installedApps.firstOrNull { it.isSelectedAsStudyApp }) }
    var selectedFocusLevel by remember { mutableIntStateOf(2) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val totalEndMinutes = (startHour * 60 + startMinute + durationMinutes).coerceAtMost(23 * 60 + 59)
    val endHour = totalEndMinutes / 60
    val endMinute = totalEndMinutes % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Create Study Schedule",
            subtitle = "Smart alarm + overlap conflict protection",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (validationError != null) {
                GlassCard(accentBorderColor = CoralAlert) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CoralAlert)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoralAlert,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 1. Session Title & Subject Selection
            GlassCard {
                Text("1. Session Details & Subject", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Session Title (e.g. Dynamic Programming Drill)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_schedule_title_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Select Study Subject:", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { subject ->
                        FilterChip(
                            selected = selectedSubject.id == subject.id,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject.name) }
                        )
                    }
                }
            }

            // 2. Time, Duration, Date & Repeat Rules
            GlassCard {
                Text("2. Time Window & Repeat Schedule", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Start Time", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = String.format("%02d:%02d", startHour, startMinute),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = ElectricCyan
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { startHour = (startHour + 23) % 24; validationError = null }) { Text("-1h") }
                        OutlinedButton(onClick = { startHour = (startHour + 1) % 24; validationError = null }) { Text("+1h") }
                        OutlinedButton(onClick = { startMinute = (startMinute + 15) % 60; validationError = null }) { Text("+15m") }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = String.format("Computed End Time: %02d:%02d (%d mins duration)", endHour, endMinute, durationMinutes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldSuccess
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = durationMinutes == mins,
                            onClick = { durationMinutes = mins; validationError = null },
                            label = { Text("${mins}m") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Date / Repeat Pattern:", style = MaterialTheme.typography.labelLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Repeat Every Day")
                    Switch(
                        checked = isDailyRepeat,
                        onCheckedChange = { isDailyRepeat = it; validationError = null }
                    )
                }

                if (!isDailyRepeat) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val dayLabels = listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
                        dayLabels.forEach { (dayNum, label) ->
                            val isSelected = selectedWeekdays.contains(dayNum)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) selectedWeekdays.remove(dayNum) else selectedWeekdays.add(dayNum)
                                    validationError = null
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0L to "Today", 1L to "Tomorrow", 2L to "In 2 Days").forEach { (offset, label) ->
                            FilterChip(
                                selected = dateOffsetDays == offset,
                                onClick = { dateOffsetDays = offset },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // 3. Smart Alarm Sound, Vibration & Pre-Reminder
            GlassCard {
                Text("3. Smart Alarm & Reminder Settings", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                Spacer(modifier = Modifier.height(8.dp))
                AlarmSoundOption.entries.forEach { sound ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSound = sound }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                tint = if (selectedSound == sound) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = sound.label,
                                fontWeight = if (selectedSound == sound) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedSound == sound) ElectricCyan else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = {
                            selectedSound = sound
                            onPreviewAlarmSound(sound.id)
                        }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Preview alarm sound", tint = ElectricCyan)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Alarm Vibration")
                    Switch(checked = vibrationEnabled, onCheckedChange = { vibrationEnabled = it })
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("Pre-Session Reminder:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Off", 5 to "5m before", 10 to "10m before", 15 to "15m before").forEach { (mins, label) ->
                        FilterChip(
                            selected = preReminderMinutes == mins,
                            onClick = { preReminderMinutes = mins },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // 4. Target Study Application & Focus Mode Level
            GlassCard {
                Text("4. Target Study App & Focus Level", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "When you tap START STUDY on the alarm notification, this study app will open automatically:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTargetApp == null,
                        onClick = { selectedTargetApp = null },
                        label = { Text("Study Focus Pro Timer") }
                    )
                    installedApps.take(6).forEach { app ->
                        FilterChip(
                            selected = selectedTargetApp?.packageName == app.packageName,
                            onClick = { selectedTargetApp = app },
                            label = { Text(app.appName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Focus Enforcement Level:", style = MaterialTheme.typography.labelLarge)
                FocusLevel.entries.forEach { level ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedFocusLevel = level.level }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedFocusLevel == level.level,
                            onCheckedChange = { selectedFocusLevel = level.level }
                        )
                        Column {
                            Text(level.title, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = level.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
            Button(
                onClick = {
                    val repeatCsv = if (isDailyRepeat) "1,2,3,4,5,6,7" else selectedWeekdays.sorted().joinToString(",")
                    onSaveSchedule(
                        title,
                        selectedSubject,
                        LocalDate.now().plusDays(dateOffsetDays).toEpochDay(),
                        startHour,
                        startMinute,
                        endHour,
                        endMinute,
                        isDailyRepeat,
                        repeatCsv,
                        selectedSound.id,
                        vibrationEnabled,
                        preReminderMinutes,
                        selectedTargetApp?.packageName ?: "",
                        selectedTargetApp?.appName ?: "",
                        selectedFocusLevel
                    ) { errorMsg ->
                        validationError = errorMsg
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(54.dp)
                    .testTag("save_schedule_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
            ) {
                Text(
                    text = "Save Schedule & Arm Alarm",
                    color = Color(0xFF001F29),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppSelectionScreen(
    installedApps: List<InstalledAppInfo>,
    onToggleAppCategory: (InstalledAppInfo, String, Boolean) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectionModeTab by remember { mutableIntStateOf(0) } // 0 = Study Apps, 1 = Distracting Apps (Strict Focus)

    val categories = listOf("All", "PDF Reader", "Notes Application", "Educational", "E-book Reader", "Installed App")

    val filteredApps = remember(installedApps, searchQuery, selectedCategoryFilter) {
        installedApps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.appName.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == "All" || app.categoryTag == selectedCategoryFilter
            matchesQuery && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopScreenHeader(
            title = "Smart Application Selection",
            subtitle = "Select approved study apps & distracting apps",
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectionModeTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectionModeTab == 0,
                onClick = { selectionModeTab = 0 },
                text = { Text("Approved Study Apps") }
            )
            Tab(
                selected = selectionModeTab == 1,
                onClick = { selectionModeTab = 1 },
                text = { Text("Distracting Apps (Guard)") }
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text("Search by application or package name...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_selection_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = { selectedCategoryFilter = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                val isChecked = if (selectionModeTab == 0) {
                    app.isSelectedAsStudyApp
                } else {
                    app.isSelectedAsDistractingApp
                }
                val categoryKey = if (selectionModeTab == 0) "STUDY_TOOL" else "DISTRACTING"

                GlassCard(
                    accentBorderColor = if (isChecked) {
                        if (selectionModeTab == 0) EmeraldSuccess.copy(alpha = 0.6f)
                        else CoralAlert.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }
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
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.appName.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ElectricCyan.copy(alpha = 0.14f),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = app.categoryTag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectionModeTab == 0) {
                                IconButton(
                                    onClick = { onLaunchApp(app) },
                                    modifier = Modifier.testTag("launch_app_${app.packageName}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Launch,
                                        contentDescription = "Launch ${app.appName}",
                                        tint = ElectricCyan
                                    )
                                }
                            }
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    onToggleAppCategory(app, categoryKey, checked)
                                }
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
