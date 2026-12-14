package org.example.project.ui.notes

import org.example.project.ui.schedule.DaySchedule
import java.text.SimpleDateFormat
import java.util.*

fun findCurrentLesson(schedule: List<DaySchedule>): String? {
    val now = Calendar.getInstance()

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val todayDate = dateFormat.format(now.time)

    val todaySchedule = schedule.find { it.date == todayDate } ?: return null

    val currentTime = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

    for (lesson in todaySchedule.lessons) {
        val times = lesson.time.split("-")
        if (times.size == 2) {
            val startMinutes = parseTimeToMinutes(times[0].trim())
            val endMinutes = parseTimeToMinutes(times[1].trim())

            if (currentTime >= startMinutes && currentTime <= endMinutes + 10) {
                return lesson.subject // Повертаємо назву предмету
            }
        }
    }
    return null
}

private fun parseTimeToMinutes(time: String): Int {
    val parts = time.split(":")
    return if (parts.size == 2) {
        parts[0].toInt() * 60 + parts[1].toInt()
    } else 0
}