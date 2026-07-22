package global.app.globalintelligence.service.generate

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import global.app.globalintelligence.model.SuggestionResponse
import kotlinx.serialization.json.Json

interface GenerateService {

    suspend fun generateSuggestions(
        query: String,
        length:Int,
    ) : Result<List<String>>
}

class GenerateServiceImpl : GenerateService {

    private val generativeModel = Firebase.ai.generativeModel(
        modelName = "gemini-2.5-flash",
        systemInstruction = content {
            text("You are a search suggestion engine. You output only valid JSON.")
        },
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            temperature = 0.2f
        }
    )

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    override suspend fun generateSuggestions(
        query: String,
        length: Int
    ): Result<List<String>> {

        return runCatching {

            val prompt = """
                Generate 3 concise search suggestions for the query: "$query".
                Each suggestion must be approximately $length characters long.
                Use the schema: {"suggestions": ["...", "...", "..."]}
            """.trimIndent()

            val response = generativeModel.generateContent(prompt)
            val responseText = response.text ?: throw Exception("Empty Ai response")

            val cleanJson = responseText
                .removeSurrounding("```json", "```")
                .trim()

            json.decodeFromString<SuggestionResponse>(cleanJson)
                .suggestions
        } .onFailure { error ->
            if (error.message?.contains("AppCheck", ignoreCase = true) == true) {
                Log.e("GenerateServiceImpl", "AppCheck error")
            }
            Log.e("GenerateServiceImpl", "Generation failed", error)
        }
    }
}