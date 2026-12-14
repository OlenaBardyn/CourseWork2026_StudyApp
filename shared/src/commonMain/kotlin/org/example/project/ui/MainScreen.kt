package org.example.project.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.example.project.ui.chat.AiChatScreen
import org.example.project.ui.notes.Note
import org.example.project.ui.notes.NotesScreen
import org.example.project.ui.pomodoro.PomodoroScreen
import org.example.project.ui.schedule.FileStorage
import org.example.project.ui.schedule.ScheduleScreen
import org.example.project.ui.schedule.ScheduleStorage
import org.example.project.ui.schedule.fetchScheduleRaw
import org.example.project.ui.schedule.parseScheduleHtml

enum class Tab(val title: String) {
    Schedule("Розклад"),
    Pomodoro("Помодоро"),
    Chat("ШІ Чат"),
    Notes("Нотатки")
}

@Composable
fun MainScreen(fileStorage: FileStorage) {
    var currentTab by remember { mutableStateOf(Tab.Schedule) }

    // Стан таймера
    var focusMinutes by remember { mutableStateOf(25) }
    var breakMinutes by remember { mutableStateOf(5) }
    var isFocus by remember { mutableStateOf(true) }
    var secondsLeft by remember { mutableStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var plantStage by remember { mutableStateOf(0) }

    //  Сховище
    val storage = remember { ScheduleStorage(fileStorage) }
    val scope = rememberCoroutineScope()

    // Стан розкладу
    var groupName by remember { mutableStateOf(storage.loadGroupName()) }
    var schedule by remember { mutableStateOf(storage.loadSchedule()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Стан нотаток ─
    val notesJson = remember { Json { ignoreUnknownKeys = true; prettyPrint = true } }
    var notes by remember {
        mutableStateOf(
            try {
                val raw = fileStorage.readFile("notes.json")
                if (raw != null) notesJson.decodeFromString<List<Note>>(raw) else emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        )
    }

    // Таймер
    LaunchedEffect(isRunning, isFocus) {
        if (!isRunning) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
        if (isFocus) plantStage = (plantStage + 1).coerceAtMost(4)
        isFocus = !isFocus
        secondsLeft = if (isFocus) focusMinutes * 60 else breakMinutes * 60
        isRunning = false
    }

    LaunchedEffect(focusMinutes, breakMinutes) {
        if (!isRunning) {
            secondsLeft = if (isFocus) focusMinutes * 60 else breakMinutes * 60
        }
    }

    Row(Modifier.fillMaxSize()) {
        NavigationRail {
            Tab.entries.forEach { tab ->
                NavigationRailItem(
                    selected = currentTab == tab,
                    onClick = { currentTab = tab },
                    icon = { Text(tab.title.take(1)) },
                    label = { Text(tab.title) }
                )
            }
        }

        Box(Modifier.fillMaxSize().padding(16.dp)) {
            when (currentTab) {
                Tab.Schedule -> ScheduleScreen(
                    groupName = groupName,
                    onGroupNameChange = {
                        groupName = it
                        storage.saveGroupName(it)
                    },
                    schedule = schedule,
                    isLoading = isLoading,
                    errorMsg = errorMsg,
                    onFetch = {
                        scope.launch {
                            isLoading = true
                            errorMsg = null
                            schedule = emptyList()

                            val html = withContext(Dispatchers.IO) {
                                fetchScheduleRaw(faculty = "1005", course = "3", group = groupName)
                            }

                            if (html != null) {
                                val parsed = parseScheduleHtml(html)
                                if (parsed.isEmpty()) {
                                    errorMsg = "Розклад не знайдено. Перевірте назву групи."
                                } else {
                                    schedule = parsed
                                    storage.saveSchedule(parsed)
                                }
                            } else {
                                errorMsg = "Помилка мережі."
                            }
                            isLoading = false
                        }
                    },
                    onUpdateSchedule = { updated ->
                        schedule = updated
                        storage.saveSchedule(updated)
                    }
                )
                Tab.Pomodoro -> PomodoroScreen(
                    focusMinutes = focusMinutes,
                    breakMinutes = breakMinutes,
                    onFocusChange = { focusMinutes = it.coerceAtLeast(1) },
                    onBreakChange = { breakMinutes = it.coerceAtLeast(1) },
                    secondsLeft = secondsLeft,
                    isFocus = isFocus,
                    isRunning = isRunning,
                    plantStage = plantStage,
                    onStart = { isRunning = true },
                    onPause = { isRunning = false },
                    onReset = {
                        isRunning = false
                        isFocus = true
                        secondsLeft = focusMinutes * 60
                    }
                )
                Tab.Chat -> AiChatScreen()
                Tab.Notes -> NotesScreen(
                    schedule = schedule,
                    notes = notes,
                    onNotesChange = { updated ->
                        notes = updated
                        fileStorage.writeFile("notes.json", notesJson.encodeToString(updated))
                    }
                )
            }
        }
    }
}