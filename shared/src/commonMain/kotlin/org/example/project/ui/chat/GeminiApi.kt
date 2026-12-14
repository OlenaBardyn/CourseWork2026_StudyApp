package org.example.project.ui.chat

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GeminiContent(val parts: List<GeminiPart>)

@Serializable
data class GeminiRequest(val contents: List<GeminiContent>)

@Serializable
data class GeminiCandidate(val content: GeminiContent)

@Serializable
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

class GeminiApi(private val apiKey: String) {
    private val client = HttpClient()
    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models"

    // Налаштовуємо Json для ігнорування невідомих полів
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateContent(prompt: String): String? {
        val requestObj = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
        )

        val requestJson = json.encodeToString(requestObj)

        val response = client.post("$baseUrl/gemini-flash-latest:generateContent") {
            contentType(ContentType.Application.Json)
            url { parameters.append("key", apiKey) }
            setBody(requestJson)
        }

        val responseText = response.bodyAsText()
        println("--- ВІДПОВІДЬ GEMINI ---")
        println("Статус: ${response.status.value}")
        println("Тіло: $responseText")
        println("------------------------")

        if (response.status.isSuccess()) {
            return try {
                val parsed = json.decodeFromString<GeminiResponse>(responseText)
                parsed.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            } catch (e: Exception) {
                println("Помилка парсингу: ${e.message}")
                null
            }
        }
        return null
    }
}