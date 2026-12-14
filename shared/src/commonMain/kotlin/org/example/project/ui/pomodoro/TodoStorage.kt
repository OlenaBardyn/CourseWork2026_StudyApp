package org.example.project.ui.pomodoro

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File


private val TODO_FILE = File("todo_list.txt")


fun saveTodos(todos: List<TodoItem>) {
    try {
        TODO_FILE.writeText(
            todos.joinToString("\n") { "${it.id}|${it.text}|${it.done}" }
        )
    } catch (e: Exception) {
    }
}

fun loadTodos(): List<TodoItem> {
    return try {
        if (!TODO_FILE.exists()) return emptyList()
        TODO_FILE.readLines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size != 3) return@mapNotNull null
            TodoItem(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                text = parts[1],
                done = parts[2].toBoolean()
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}