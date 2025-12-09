package org.group1.transport.network

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.group1.transport.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * Response from AI with status indicating if problem is solvable
 */
data class AiResponse(
    val message: String,
    val status: String // "SOLVABLE" or "NOT_SOLVABLE"
)

/**
 * Chat message for display
 */
data class ChatMessage(
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Service for communicating with Gemini AI API
 */
class GeminiApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val apiKey = BuildConfig.GEMINI_API_KEY

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-lite:generateContent"
    }

    /**
     * Load context JSON from assets
     */
    private fun loadContextFromAssets(): String {
        return try {
            context.assets.open("ai_context.json").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            "{}"
        }
    }

    /**
     * Send a message to Gemini AI and get a response
     * The AI is instructed to return a strict JSON format with message and status
     */
    suspend fun sendMessage(userMessage: String): Result<AiResponse> = withContext(Dispatchers.IO) {
        try {
            if (apiKey.isEmpty()) {
                return@withContext Result.failure(Exception("API key not configured. Please add GEMINI_API_KEY to local.properties and REBUILD the project (Build > Rebuild Project)."))
            }

            val appContext = loadContextFromAssets()

            // Create the prompt with instructions for structured JSON response
            val systemPrompt = """
                You are a helpful customer support AI assistant for a public transportation app called "Viešas Transportas".
                
                Here is the app context and information you should use to help users:
                $appContext
                
                IMPORTANT INSTRUCTIONS:
                1. Analyze the user's question/problem
                2. If you can help solve the problem or answer the question using the app context, set status to "SOLVABLE"
                3. If the problem requires human intervention, technical support, or is outside your knowledge, set status to "NOT_SOLVABLE"
                4. Always respond in the SAME LANGUAGE as the user's message
                5. Be concise and helpful
                
                You MUST respond with ONLY a valid JSON object in this exact format (no markdown, no code blocks, just pure JSON):
                {"message": "Your helpful response here", "status": "SOLVABLE"}
                or
                {"message": "Explanation of why you cannot help", "status": "NOT_SOLVABLE"}
            """.trimIndent()

            val fullPrompt = "$systemPrompt\n\nUser's question: $userMessage"

            // Create request body for Gemini API
            val requestBody = JsonObject().apply {
                add("contents", gson.toJsonTree(listOf(
                    mapOf(
                        "parts" to listOf(
                            mapOf("text" to fullPrompt)
                        )
                    )
                )))
                add("generationConfig", JsonObject().apply {
                    addProperty("temperature", 0.7)
                    addProperty("maxOutputTokens", 1024)
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("API error: ${response.code} - $responseBody"))
            }

            if (responseBody == null) {
                return@withContext Result.failure(Exception("Empty response from API"))
            }

            // Parse Gemini response
            val jsonResponse = JsonParser.parseString(responseBody).asJsonObject
            val candidates = jsonResponse.getAsJsonArray("candidates")

            if (candidates == null || candidates.size() == 0) {
                return@withContext Result.failure(Exception("No response generated"))
            }

            val content = candidates[0].asJsonObject
                .getAsJsonObject("content")
                .getAsJsonArray("parts")[0].asJsonObject
                .get("text").asString

            // Parse the AI's JSON response
            val aiResponse = parseAiResponse(content)
            Result.success(aiResponse)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Parse the AI response JSON string into AiResponse object
     */
    private fun parseAiResponse(responseText: String): AiResponse {
        return try {
            // Clean up the response in case there's any markdown formatting
            val cleanedResponse = responseText
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val json = JsonParser.parseString(cleanedResponse).asJsonObject
            AiResponse(
                message = json.get("message")?.asString ?: "I couldn't process your request.",
                status = json.get("status")?.asString ?: "NOT_SOLVABLE"
            )
        } catch (e: Exception) {
            // If parsing fails, treat the whole response as the message
            AiResponse(
                message = responseText,
                status = "SOLVABLE"
            )
        }
    }
}

