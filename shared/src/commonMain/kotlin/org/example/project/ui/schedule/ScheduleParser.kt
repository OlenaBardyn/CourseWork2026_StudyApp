package org.example.project.ui.schedule

import kotlinx.serialization.Serializable

@Serializable
data class Lesson(
    val date: String,
    val time: String,
    val subject: String,
    val type: String,
    val teacher: String,
    val room: String
)

@Serializable
data class DaySchedule(
    val date: String,
    val dayName: String,
    val lessons: List<Lesson>
)

fun parseScheduleHtml(html: String): List<DaySchedule> {
    val result = mutableListOf<DaySchedule>()

    // 1. Знаходимо всі заголовки днів (h4 з датою)
    val dayRegex = Regex("""<h4[^>]*>(.*?)</h4>""", RegexOption.DOT_MATCHES_ALL)
    val dayMatches = dayRegex.findAll(html).toList()

    for (i in dayMatches.indices) {
        val headerText = dayMatches[i].groupValues[1]
        val dateMatch = Regex("""(\d{2}\.\d{2}\.\d{4})""").find(headerText) ?: continue
        val date = dateMatch.value

        // Назва дня
        val dayName = Regex("""<small>(.*?)</small>""")
            .find(headerText)?.groupValues?.get(1)?.trim() ?: ""

        // Беремо шматок HTML від поточного заголовка до наступного
        val startIndex = dayMatches[i].range.last + 1
        val endIndex = if (i + 1 < dayMatches.size) dayMatches[i + 1].range.first else html.length
        val dayHtml = html.substring(startIndex, endIndex)

        val lessons = mutableListOf<Lesson>()

        // 2. Шукаємо рядки таблиці
        val trRegex = Regex("""<tr[^>]*>(.*?)</tr>""", RegexOption.DOT_MATCHES_ALL)

        trRegex.findAll(dayHtml).forEach { trMatch ->
            val rowContent = trMatch.groupValues[1]

            // Перевіряємо, чи є в рядку хоч якась ознака пари
            if (!rowContent.contains("p_name") && !rowContent.contains("t_name")) {
                return@forEach // порожній рядок
            }

            // Знаходимо всі <td> в цьому рядку
            val tdRegex = Regex("""<td[^>]*>(.*?)</td>""", RegexOption.DOT_MATCHES_ALL)
            val cells = tdRegex.findAll(rowContent).map { it.groupValues[1] }.toList()

            if (cells.isEmpty()) return@forEach

            // Перша комірка зазвичай містить час
            val time = cells[0]
                .replace(Regex("<[^>]*>"), " ")
                .trim()
                .replace(Regex("\\s+"), "-")

            // Решта комірок — це вміст заняття
            val contentHtml = cells.drop(1).joinToString(" ")

            // Розбиваємо на блоки (якщо в одній комірці кілька груп)
            val blocks = splitIntoLessonBlocks(contentHtml)

            blocks.forEach { block ->
                val subject = Regex("""<span class="p_name">(.*?)</span>""")
                    .find(block)?.groupValues?.get(1)?.trim() ?: ""
                if (subject.isBlank()) return@forEach

                val type = Regex("""<span class="p_type_name">(.*?)</span>""")
                    .find(block)?.groupValues?.get(1)?.trim() ?: ""
                val teacher = Regex("""<span class="t_name">(.*?)</span>""")
                    .find(block)?.groupValues?.get(1)?.trim() ?: ""
                val room = Regex("""<span class="room_name">(.*?)</span>""")
                    .find(block)?.groupValues?.get(1)?.trim() ?: ""

                lessons.add(
                    Lesson(
                        date = date,
                        time = time,
                        subject = subject,
                        type = type,
                        teacher = teacher,
                        room = room
                    )
                )
            }
        }

        // Перевіряємо, чи немає вже такого дня (щоб уникнути дублювання ключів)
        val existingDay = result.find { it.date == date }
        if (existingDay != null) {
            // Якщо день вже є, просто додаємо до нього нові пари (якщо вони є)
            val updatedLessons = existingDay.lessons + lessons
            result[result.indexOf(existingDay)] = existingDay.copy(lessons = updatedLessons)
        } else {
            result.add(DaySchedule(date, dayName, lessons))
        }
    }

    return result
}

private fun splitIntoLessonBlocks(contentHtml: String): List<String> {
    val pNameRegex = Regex("""<span class="p_name">""")
    val positions = pNameRegex.findAll(contentHtml).map { it.range.first }.toList()

    if (positions.isEmpty()) return emptyList()
    if (positions.size == 1) return listOf(contentHtml)

    val blocks = mutableListOf<String>()
    for (idx in positions.indices) {
        val start = positions[idx]
        val end = if (idx + 1 < positions.size) positions[idx + 1] else contentHtml.length
        blocks.add(contentHtml.substring(start, end))
    }
    return blocks
}