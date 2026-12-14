package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.example.project.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = object : org.example.project.ui.schedule.FileStorage {
            override fun readFile(path: String): String? = null
            override fun writeFile(path: String, content: String) {}
        }
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(fileStorage = storage)
                }
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            MainScreen(fileStorage = object : org.example.project.ui.schedule.FileStorage {
                override fun readFile(path: String): String? = null
                override fun writeFile(path: String, content: String) {}
            })
        }
    }
}