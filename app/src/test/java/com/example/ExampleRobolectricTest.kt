package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.studyfocuspro.data.entity.StudyScheduleEntity
import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.domain.usecase.CalculateAnalyticsUseCase
import com.studyfocuspro.domain.usecase.ValidateScheduleOverlapUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app_name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Study Focus Pro", appName)
    }

    @Test
    fun `validate schedule overlap prevents conflicting study windows`() {
        val validator = ValidateScheduleOverlapUseCase()
        val today = LocalDate.now().toEpochDay()
        val existing = listOf(
            StudyScheduleEntity(
                id = 1L,
                title = "Algorithms Practice",
                subjectId = 1L,
                subjectName = "Algorithms",
                subjectColorHex = 0xFF00E5FF,
                dateEpochDay = today,
                startHour = 18,
                startMinute = 0,
                endHour = 19,
                endMinute = 30,
                durationMinutes = 90,
                repeatDaysCsv = "1,2,3,4,5",
                isDailyRepeat = false
            )
        )

        val overlappingResult = validator.execute(
            candidateTitle = "Physics Lab Prep",
            startHour = 18,
            startMinute = 30,
            endHour = 19,
            endMinute = 45,
            dateEpochDay = today,
            isDailyRepeat = false,
            repeatDaysCsv = "1",
            existingSchedules = existing
        )
        assertTrue(overlappingResult is ValidateScheduleOverlapUseCase.ValidationResult.Invalid)

        val validResult = validator.execute(
            candidateTitle = "Physics Lab Prep",
            startHour = 20,
            startMinute = 0,
            endHour = 21,
            endMinute = 0,
            dateEpochDay = today,
            isDailyRepeat = false,
            repeatDaysCsv = "1",
            existingSchedules = existing
        )
        assertTrue(validResult is ValidateScheduleOverlapUseCase.ValidationResult.Valid)
    }

    @Test
    fun `calculate analytics aggregates daily weekly and streak metrics accurately`() {
        val analyticsUseCase = CalculateAnalyticsUseCase()
        val today = LocalDate.now().toEpochDay()
        val sessions = listOf(
            StudySessionEntity(
                id = 1L,
                title = "Session 1",
                subjectId = 1L,
                subjectName = "Math",
                subjectColorHex = 0xFF00E5FF,
                startTimeMillis = 1000L,
                endTimeMillis = 2000L,
                plannedMinutes = 60,
                actualMinutes = 60,
                status = "COMPLETED",
                focusPointsEarned = 120,
                dateEpochDay = today
            ),
            StudySessionEntity(
                id = 2L,
                title = "Session 2",
                subjectId = 2L,
                subjectName = "Physics",
                subjectColorHex = 0xFF2979FF,
                startTimeMillis = 1000L,
                endTimeMillis = 2000L,
                plannedMinutes = 45,
                actualMinutes = 45,
                status = "COMPLETED",
                focusPointsEarned = 90,
                dateEpochDay = today - 1
            )
        )

        val summary = analyticsUseCase.execute(sessions = sessions, dailyTargetMinutes = 120)
        assertEquals(60, summary.todayMinutes)
        assertEquals(105, summary.weeklyMinutes)
        assertEquals(2, summary.currentStreakDays)
        assertEquals(210, summary.totalFocusPoints)
    }
}
