package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Study App") {
        // Використовуємо клас, який знаходиться в іншому файлі
        val storage = DesktopFileStorage()
        App(fileStorage = storage)
    }
}