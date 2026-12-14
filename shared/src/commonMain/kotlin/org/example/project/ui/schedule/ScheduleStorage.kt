package org.example.project.ui.schedule

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Інтерфейс, який шукає App.kt та MainScreen.kt
interface FileStorage {
    fun readFile(path: String): String?
    fun writeFile(path: String, content: String)
}

class ScheduleStorage(private val fileStorage: FileStorage) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }
    private val schedulePath = "schedule.json"
    private val groupNamePath = "group_name.txt"

    fun saveSchedule(schedule: List<DaySchedule>) {
        fileStorage.writeFile(schedulePath, json.encodeToString(schedule))
    }

    fun loadSchedule(): List<DaySchedule> {
        val data = fileStorage.readFile(schedulePath) ?: return emptyList()
        return try {
            json.decodeFromString(data)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveGroupName(name: String) {
        fileStorage.writeFile(groupNamePath, name)
    }

    fun loadGroupName(): String {
        return fileStorage.readFile(groupNamePath) ?: "ФЕІ-36с"
    }
}