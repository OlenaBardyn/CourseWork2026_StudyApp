package org.example.project.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import java.net.URLEncoder
import java.nio.charset.Charset

val httpClient = HttpClient()

suspend fun fetchScheduleRaw(faculty: String, course: String, group: String): String? {
    return try {
        val response: HttpResponse = httpClient.post("https://dekanat.lnu.edu.ua/cgi-bin/timetable.cgi?n=700") {
            header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            header("Origin", "https://dekanat.lnu.edu.ua")
            header("Referer", "https://dekanat.lnu.edu.ua/cgi-bin/timetable.cgi?n=700")
            header(HttpHeaders.ContentType, "application/x-www-form-urlencoded; charset=windows-1251")

            val formBody = buildString {
                append("faculty=${faculty.encodeURLParameter()}&")
                append("teacher=&")
                append("course=${course.encodeURLParameter()}&")
                append("group=${group.encodeURLParameter()}&")
                append("n=700")
            }
            setBody(formBody)
        }

        if (response.status.value in 200..299) {
            val bytes = response.bodyAsBytes()
            String(bytes, Charset.forName("windows-1251"))
        } else null
    } catch (e: Exception) {
        println("Помилка: ${e.message}")
        null
    }
}

fun String.encodeURLParameter(): String = URLEncoder.encode(this, "windows-1251")

@Composable
fun ScheduleScreen(
    groupName: String,
    onGroupNameChange: (String) -> Unit,
    schedule: List<DaySchedule>,
    isLoading: Boolean,
    errorMsg: String?,
    onFetch: () -> Unit,
    onUpdateSchedule: (List<DaySchedule>) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var editingDay by remember { mutableStateOf<DaySchedule?>(null) }
    var editingLesson by remember { mutableStateOf<Lesson?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = groupName,
            onValueChange = onGroupNameChange,
            label = { Text("Група") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onFetch,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && groupName.isNotBlank()
        ) {
            Text(if (isLoading) "Завантаження..." else "Отримати розклад")
        }

        if (errorMsg != null) {
            Text(errorMsg, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(schedule) { day ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${day.date} — ${day.dayName}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            IconButton(onClick = {
                                editingDay = day
                                editingLesson = null
                                showEditDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = "Додати пару")
                            }
                        }

                        if (day.lessons.isEmpty()) {
                            Text("Немає пар", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            day.lessons.forEach { lesson ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = "${lesson.time} | ${lesson.subject} (${lesson.type})",
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${lesson.teacher} | Ауд: ${lesson.room}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingDay = day
                                        editingLesson = lesson
                                        showEditDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Редагувати")
                                    }
                                    IconButton(onClick = {
                                        val updated = schedule.map { d ->
                                            if (d.date == day.date) {
                                                d.copy(lessons = d.lessons - lesson)
                                            } else d
                                        }
                                        onUpdateSchedule(updated)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Видалити")
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && editingDay != null) {
        LessonEditDialog(
            day = editingDay!!,
            existingLesson = editingLesson,
            onDismiss = { showEditDialog = false },
            onSave = { savedLesson ->
                val updatedSchedule = schedule.map { d ->
                    if (d.date == editingDay!!.date) {
                        val newLessons = if (editingLesson != null) {
                            d.lessons.map { if (it == editingLesson) savedLesson else it }
                        } else {
                            d.lessons + savedLesson
                        }
                        d.copy(lessons = newLessons)
                    } else d
                }
                onUpdateSchedule(updatedSchedule)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun LessonEditDialog(
    day: DaySchedule,
    existingLesson: Lesson?,
    onDismiss: () -> Unit,
    onSave: (Lesson) -> Unit
) {
    var time by remember { mutableStateOf(existingLesson?.time ?: "") }
    var subject by remember { mutableStateOf(existingLesson?.subject ?: "") }
    var type by remember { mutableStateOf(existingLesson?.type ?: "") }
    var teacher by remember { mutableStateOf(existingLesson?.teacher ?: "") }
    var room by remember { mutableStateOf(existingLesson?.room ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingLesson == null) "Додати пару" else "Редагувати пару") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Час (08:30)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Предмет") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Тип") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Викладач") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Аудиторія") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        Lesson(
                            date = day.date,
                            time = time,
                            subject = subject,
                            type = type,
                            teacher = teacher,
                            room = room
                        )
                    )
                }
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}