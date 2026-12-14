package org.example.project.ui.notes

import kotlinx.serialization.Serializable
import org.example.project.ui.schedule.DaySchedule
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

@Serializable
data class Note(
    val id: String,
    val text: String,
    val timestamp: Long,
    val subjectTag: String? = null
)

fun findCurrentSubject(schedule: List<DaySchedule>): String? {
    if (schedule.isEmpty()) return null

    val now = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val todayDate = dateFormat.format(now.time)

    val todaySchedule = schedule.find { it.date.trim() == todayDate } ?: return null
    val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

    for (lesson in todaySchedule.lessons) {
        val cleanTime = lesson.time.replace(" ", "").replace("–", "-").replace(".", ":")
        val times = cleanTime.split("-")

        if (times.isNotEmpty()) {
            val start = parseTimeToMinutes(times[0])
            val end = if (times.size > 1) parseTimeToMinutes(times[1]) else start + 90

            if (currentMinutes >= start && currentMinutes <= end + 10) {
                return lesson.subject
            }
        }
    }
    return null
}

private fun parseTimeToMinutes(timeStr: String): Int {
    // Беремо лише перші 5 символів (наприклад "08:30" з "08:30:00")
    val cleanStr = timeStr.take(5)
    val parts = cleanStr.split(":")
    return if (parts.size >= 2) {
        val h = parts[0].toIntOrNull() ?: 0
        val m = parts[1].toIntOrNull() ?: 0
        h * 60 + m
    } else 0
}