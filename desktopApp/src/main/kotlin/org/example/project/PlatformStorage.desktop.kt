package org.example.project

import org.example.project.ui.schedule.FileStorage
import java.io.File

class DesktopFileStorage : FileStorage {
    override fun readFile(path: String): String? {
        val file = File(path)
        return if (file.exists()) file.readText() else null
    }

    override fun writeFile(path: String, content: String) {
        File(path).writeText(content)
    }
}