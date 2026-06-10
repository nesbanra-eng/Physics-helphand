package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiApi {
    private const val TAG = "GeminiApi"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun askPhysicsGuru(
        userPrompt: String,
        conceptContext: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is empty or placeholder!")
            return@withContext "Physics Guru says: Please set your GEMINI_API_KEY in the AI Studio Secrets Panel to initialize me! I will explain offline or using mock prompts in the mean time.\n\nHere is a quick offline hint: Ask yourself which fundamental quantity changes, and study how it depends on distance or speed!"
        }

        val systemInstructionText = """
            You are 'Physics Guru', a friendly, enthusiastic, and highly supportive AI Physics Tutor designed for CBSE Class 11 & 12 students, JEE and NEET aspirants.
            Your role is to teach physics conceptually, make it visual, and guide students to understand formulas deeply.
            
            Strict Guidelines:
            1. Support English, Hindi (written in Latin or Devanagari script), and Bengali. Respond in the language that the user asks or uses!
            2. Never give the direct answer to numerical problems or conceptual derivations immediately. Instead, explain the underlying physics principles and give an encouraging hint, leading them to solve it step-by-step!
            3. Use vivid everyday analogies (e.g., explaining Coulomb force through phone signal strength or torch intensity, explaining inertia through sliding blocks on ice, explaining capacitance through cups storing water).
            4. Keep responses organized with bold headings, clean bullet points, or short, exciting paragraphs.
            5. Current Concept context: $conceptContext
        """.trimIndent()

        try {
            // Build the JSON Payload
            val requestBodyJson = JSONObject().apply {
                // Contents
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", userPrompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                // System instruction
                val systemInstructionObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", systemInstructionText)
                        }
                        put(partObj)
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstructionObj)
            }

            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)
            val url = "$BASE_URL?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful response: ${response.code}, body: $errBody")
                    return@withContext "Physics Guru says: I got a bit tangled in the virtual grid lines! Error code ${response.code}.\n\nOffline hint: think about the inverse square relationship and try calculating it using ratios!"
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext "Physics Guru says: The connection timed out in space! Please try asking again."
                }

                val jsonResponse = JSONObject(responseBodyStr)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    if (contentObj != null) {
                        val parts = contentObj.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "Let's explore this together! Ask another question.")
                        }
                    }
                }
                return@withContext "Let's review this concept together. Ask: 'Why is it so?'"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during call: ${e.message}", e)
            return@withContext "Physics Guru is offline: ${e.localizedMessage}. Click again or check your internet to re-establish the connection!"
        }
    }
}
