package com.studyfocuspro.domain.usecase

import com.studyfocuspro.data.entity.StudyScheduleEntity
import java.time.LocalDate

class ValidateScheduleOverlapUseCase {

    sealed class ValidationResult {
        data object Valid : ValidationResult()
        data class Invalid(val message: String) : ValidationResult()
    }

    fun execute(
        candidateTitle: String,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        dateEpochDay: Long,
        isDailyRepeat: Boolean,
        repeatDaysCsv: String,
        existingSchedules: List<StudyScheduleEntity>,
        editingScheduleId: Long? = null
    ): ValidationResult {
        if (candidateTitle.isBlank()) {
            return ValidationResult.Invalid("Please enter a study session title.")
        }

        val startTotal = startHour * 60 + startMinute
        val endTotal = endHour * 60 + endMinute

        if (endTotal <= startTotal) {
            return ValidationResult.Invalid("End time must be after start time on the same day.")
        }

        val duration = endTotal - startTotal
        if (duration < 10) {
            return ValidationResult.Invalid("Study session duration must be at least 10 minutes.")
        }

        val candidateDays = parseRepeatDays(repeatDaysCsv, isDailyRepeat, dateEpochDay)

        for (existing in existingSchedules) {
            if (!existing.isEnabled) continue
            if (editingScheduleId != null && existing.id == editingScheduleId) continue

            val existingStart = existing.startHour * 60 + existing.startMinute
            val existingEnd = existing.endHour * 60 + existing.endMinute

            val timeOverlaps = startTotal < existingEnd && endTotal > existingStart
            if (!timeOverlaps) continue

            val existingDays = parseRepeatDays(
                existing.repeatDaysCsv,
                existing.isDailyRepeat,
                existing.dateEpochDay
            )

            val dayConflict = existing.isDailyRepeat ||
                isDailyRepeat ||
                existing.dateEpochDay == dateEpochDay ||
                candidateDays.intersect(existingDays).isNotEmpty()

            if (dayConflict) {
                val formattedWindow = String.format(
                    "%02d:%02d - %02d:%02d",
                    existing.startHour,
                    existing.startMinute,
                    existing.endHour,
                    existing.endMinute
                )
                return ValidationResult.Invalid(
                    "Schedule overlaps with \"${existing.title}\" ($formattedWindow). Please choose a non-conflicting time slot."
                )
            }
        }

        return ValidationResult.Valid
    }

    private fun parseRepeatDays(
        csv: String,
        isDaily: Boolean,
        dateEpochDay: Long
    ): Set<Int> {
        if (isDaily) return (1..7).toSet()
        val parsed = csv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
        if (parsed.isNotEmpty()) return parsed
        return setOf(LocalDate.ofEpochDay(dateEpochDay).dayOfWeek.value)
    }
}
