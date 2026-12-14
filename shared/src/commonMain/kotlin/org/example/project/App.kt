package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
// Імпорт FileStorage обов'язковий!
import org.example.project.ui.schedule.FileStorage
import org.example.project.ui.MainScreen

@Composable
fun App(fileStorage: FileStorage) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            MainScreen(fileStorage = fileStorage)
        }
    }
}