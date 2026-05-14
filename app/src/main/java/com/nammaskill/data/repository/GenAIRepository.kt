package com.nammaskill.data.repository

import com.nammaskill.data.model.Candidate
import com.nammaskill.data.model.CourseBatch
import com.nammaskill.data.model.CourseRecommendation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GenAIRepository @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        // Replace with actual API key from secure config (BuildConfig / Secrets Gradle plugin)
        private const val ANTHROPIC_API_URL = "https://api.anthropic.com/v1/messages"
        private const val MODEL = "claude-opus-4-5"
        private const val API_KEY_PLACEHOLDER = "YOUR_ANTHROPIC_API_KEY"
    }

    /**
     * Generate a structured Candidate Summary Profile for a job application.
     */
    suspend fun generateCandidateSummary(
        candidate: Candidate,
        targetBatch: CourseBatch,
        language: String = "en"
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val langInstruction = when (language) {
                "hi" -> "Respond in Hindi."
                "kn" -> "Respond in Kannada."
                "ta" -> "Respond in Tamil."
                "te" -> "Respond in Telugu."
                else -> "Respond in English."
            }

            val prompt = """
                You are a career counselor helping a vocational training applicant create a structured profile summary.
                $langInstruction
                
                Candidate Details:
                - Name: ${candidate.name}
                - Age: calculated from DOB
                - Education: ${candidate.education}
                - District: ${candidate.district}
                - Gender: ${candidate.gender}
                - Preferred Trades: ${candidate.preferredTrades.joinToString(", ")}
                
                Applied Course:
                - Trade: ${targetBatch.tradeName}
                - Center: ${targetBatch.centerName}
                - Duration: ${targetBatch.durationMonths} months
                - Eligibility Required: ${targetBatch.eligibility}
                
                Generate a professional, concise Candidate Summary Profile (150-200 words) that:
                1. Highlights the candidate's motivation for this trade
                2. Mentions their educational background and suitability
                3. States their career goals
                4. Is written in first person
                5. Is encouraging and professional
                
                Output ONLY the summary text, no additional formatting.
            """.trimIndent()

            callAnthropicAPI(prompt)
        }
    }

    /**
     * Get AI-powered course recommendations based on candidate profile.
     */
    suspend fun getRecommendations(
        candidate: Candidate,
        availableBatches: List<CourseBatch>,
        language: String = "en"
    ): Result<List<CourseRecommendation>> = withContext(Dispatchers.IO) {
        runCatching {
            val batchesJson = availableBatches.take(20).joinToString("\n") { batch ->
                "ID:${batch.id} Trade:${batch.tradeName} District:${batch.district} " +
                "Duration:${batch.durationMonths}mo Seats:${batch.availableSeats} " +
                "Eligibility:${batch.eligibility}"
            }

            val prompt = """
                You are a vocational guidance counselor for India's Skill Development program.
                
                Candidate Profile:
                - Education: ${candidate.education}
                - District: ${candidate.district}
                - Preferred Trades: ${candidate.preferredTrades.joinToString(", ")}
                - Age group: Young adult
                
                Available Course Batches:
                $batchesJson
                
                Recommend the TOP 5 most suitable batches for this candidate.
                Return ONLY a JSON array in this exact format:
                [
                  {"batchId": "id", "score": 0.95, "reason": "Short reason why this fits"},
                  ...
                ]
                No other text, just the JSON array.
            """.trimIndent()

            val responseText = callAnthropicAPI(prompt)

            // Parse JSON response
            val jsonArray = JSONArray(responseText.trim())
            (0 until jsonArray.length()).map { i ->
                val obj = jsonArray.getJSONObject(i)
                val batchId = obj.getString("batchId")
                CourseRecommendation(
                    batchId = batchId,
                    score = obj.getDouble("score").toFloat(),
                    reason = obj.getString("reason"),
                    batch = availableBatches.find { it.id == batchId }
                )
            }.filter { it.batch != null }
        }
    }

    /**
     * Translate UI strings dynamically (for less common strings not in resources).
     */
    suspend fun translateText(text: String, targetLanguage: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val langName = when (targetLanguage) {
                    "hi" -> "Hindi"
                    "kn" -> "Kannada"
                    "ta" -> "Tamil"
                    "te" -> "Telugu"
                    else -> return@runCatching text
                }
                val prompt = "Translate the following text to $langName. " +
                    "Return ONLY the translated text, nothing else:\n\n$text"
                callAnthropicAPI(prompt)
            }
        }

    private fun callAnthropicAPI(prompt: String): String {
        val requestBody = JSONObject().apply {
            put("model", MODEL)
            put("max_tokens", 1024)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
        }.toString()

        val request = Request.Builder()
            .url(ANTHROPIC_API_URL)
            .addHeader("x-api-key", API_KEY_PLACEHOLDER)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = okHttpClient.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")

        if (!response.isSuccessful) {
            throw Exception("API call failed: ${response.code} - $responseBody")
        }

        val jsonResponse = JSONObject(responseBody)
        return jsonResponse
            .getJSONArray("content")
            .getJSONObject(0)
            .getString("text")
    }
}
