package org.example.project.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.ui.schedule.DaySchedule

@Composable
fun NotesScreen(
    schedule: List<DaySchedule>,
    notes: List<Note>,
    onNotesChange: (List<Note>) -> Unit
) {
    var noteText by remember { mutableStateOf("") }
    val currentSubject = remember(schedule) { findCurrentSubject(schedule) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Нотатки", style = MaterialTheme.typography.headlineSmall)

        if (currentSubject != null) {
            Text(
                text = "Зараз йде пара: $currentSubject",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Нова нотатка") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (noteText.isNotBlank()) {
                        val newNote = Note(
                            id = System.currentTimeMillis().toString(),
                            text = noteText,
                            timestamp = System.currentTimeMillis(),
                            subjectTag = currentSubject
                        )
                        onNotesChange(notes + newNote)
                        noteText = ""
                    }
                }
            ) {
                Text("Додати")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(note.text)
                        if (note.subjectTag != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = note.subjectTag,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                onNotesChange(notes.filter { it.id != note.id })
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Видалити", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}