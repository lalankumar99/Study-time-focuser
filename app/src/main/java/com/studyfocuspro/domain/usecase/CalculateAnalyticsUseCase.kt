package com.studyfocuspro.domain.usecase

import com.studyfocuspro.data.entity.StudySessionEntity
import com.studyfocuspro.domain.model.AnalyticsSummary
import com.studyfocuspro.domain.model.DailyStudyPoint
import com.studyfocuspro.domain.model.SubjectBreakdown
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class CalculateAnalyticsUseCase {

    fun execute(
        sessions: List<StudySessionEntity>,
        dailyTargetMinutes: Int
    ): AnalyticsSummary {
        val todayEpoch = LocalDate.now().toEpochDay()
        val sevenDaysAgoEpoch = todayEpoch - 6
        val thirtyDaysAgoEpoch = todayEpoch - 29

        val completedOrPartial = sessions.filter { it.status != "MISSED" }
        val todayMinutes = completedOrPartial
            .filter { it.dateEpochDay == todayEpoch }
            .sumOf { it.actualMinutes }

        val weeklyMinutes = completedOrPartial
            .filter { it.dateEpochDay in sevenDaysAgoEpoch..todayEpoch }
            .sumOf { it.actualMinutes }

        val monthlyMinutes = completedOrPartial
            .filter { it.dateEpochDay in thirtyDaysAgoEpoch..todayEpoch }
            .sumOf { it.actualMinutes }

        val completedCount = sessions.count { it.status == "COMPLETED" }
        val missedCount = sessions.count { it.status == "MISSED" }
        val totalFocusPoints = sessions.sumOf { it.focusPointsEarned }

        // Weekly chart points (oldest to today)
        val weeklyChart = (6 downTo 0).map { offset ->
            val dayEpoch = todayEpoch - offset
            val date = LocalDate.ofEpochDay(dayEpoch)
            val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            val mins = completedOrPartial
                .filter { it.dateEpochDay == dayEpoch }
                .sumOf { it.actualMinutes }
            DailyStudyPoint(
                dayLabel = label,
                dateEpochDay = dayEpoch,
                minutesStudied = mins,
                targetMinutes = dailyTargetMinutes
            )
        }

        // Subject-wise breakdown
        val totalMinutesAll = completedOrPartial.sumOf { it.actualMinutes }.coerceAtLeast(1)
        val subjectBreakdowns = completedOrPartial
            .groupBy { it.subjectName }
            .map { (subjectName, list) ->
                val sumMins = list.sumOf { it.actualMinutes }
                val color = list.firstOrNull()?.subjectColorHex ?: 0xFF00E5FF
                SubjectBreakdown(
                    subjectName = subjectName,
                    colorHex = color,
                    minutes = sumMins,
                    percentage = (sumMins.toFloat() / totalMinutesAll.toFloat()).coerceIn(0f, 1f)
                )
            }
            .sortedByDescending { it.minutes }

        // Streak calculation
        val activeDays = completedOrPartial
            .filter { it.actualMinutes >= 15 }
            .map { it.dateEpochDay }
            .toSet()

        var currentStreak = 0
        var checkDay = if (activeDays.contains(todayEpoch)) todayEpoch else todayEpoch - 1
        while (activeDays.contains(checkDay)) {
            currentStreak++
            checkDay--
        }

        var bestStreak = currentStreak
        val sortedDays = activeDays.sorted()
        var running = 0
        var prevDay: Long? = null
        for (d in sortedDays) {
            if (prevDay == null || d == prevDay + 1L) {
                running++
            } else {
                running = 1
            }
            if (running > bestStreak) bestStreak = running
            prevDay = d
        }

        return AnalyticsSummary(
            todayMinutes = todayMinutes,
            weeklyMinutes = weeklyMinutes,
            monthlyMinutes = monthlyMinutes,
            dailyTargetMinutes = dailyTargetMinutes,
            completedSessionsCount = completedCount,
            missedSessionsCount = missedCount,
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            totalFocusPoints = totalFocusPoints,
            weeklyChart = weeklyChart,
            subjectBreakdowns = subjectBreakdowns
        )
    }
}
