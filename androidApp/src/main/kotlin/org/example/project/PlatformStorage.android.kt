package org.example.project

import android.content.Context
import org.example.project.ui.schedule.FileStorage
import java.io.File

class AndroidFileStorage(private val context: Context) : FileStorage {
    override fun readFile(path: String): String? {
        return try {
            val file = File(context.filesDir, path)
            if (file.exists()) file.readText() else null
        } catch (e: Exception) {
            println("readFile error: ${e.message}")
            null
        }
    }

    override fun writeFile(path: String, content: String) {
        try {
            val file = File(context.filesDir, path)
            file.parentFile?.mkdirs()
            file.writeText(content)
        } catch (e: Exception) {
            println("writeFile error: ${e.message}")
        }
    }
}