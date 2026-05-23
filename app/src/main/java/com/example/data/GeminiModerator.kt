package com.example.data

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
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiModerator {
    private const val TAG = "GeminiModerator"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Checks if the post content (caption or text) is safe to upload.
     * Returns a Pair: first indicates if safe, second is the reason in Hindi.
     */
    suspend fun checkContentContentSafety(text: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Throwable) { "" }
        
        Log.d(TAG, "Checking safety using API key: ${apiKey.take(4)}... for text: $text")

        // Offline / Fallback moderation checklist first
        val lowerText = text.lowercase()
        val unsafeKeywords = listOf(
            "porn", "nude", "sexy", "ganda", "nanga", "sex", "gandi video", 
            "gali", "gndu", "bkl", "randi", "xnxx", "xvideo", "fuck", "bitch", 
            "chutiya", "madarchod", "behenchod", "saala"
        )
        
        for (keyword in unsafeKeywords) {
            if (lowerText.contains(keyword)) {
                return@withContext Pair(false, "इस पोस्ट में गंदी भाषा/सामग्री पाई गई है जो कॉकरोच जनता पार्टी के दिशानिर्देशों के खिलाफ है।")
            }
        }

        // If API Key is placeholder or missing, return the local check result
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            Log.d(TAG, "Using Local Safety Mod (No API Key)")
            return@withContext Pair(true, "सुरक्षित है (स्थानीय चेक)")
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            // Format dynamic prompt forcing a JSON structure
            val prompt = """
                You are content moderator for social application "Cockroach Janata Party (कॉकरोच जनता पार्टी)".
                Analyze if the following text contains explicit content, pornography, high vulgarity, or abuse.
                You must reply in exactly JSON format with keys "safe" (boolean) and "reason" (string explaining in clear Hindi language why it is blocked or why it is okay).
                Text to analyze: "$text"
            """.trimIndent()

            // Build request JSON
            val requestJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseStr = response.body?.string() ?: ""
                Log.d(TAG, "Gemini safety response: $responseStr")
                
                val rootJson = JSONObject(responseStr)
                val candidates = rootJson.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val textResponse = firstCandidate
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                
                val resultJson = JSONObject(textResponse.trim())
                val safe = resultJson.getBoolean("safe")
                val reason = resultJson.optString("reason", "दिशानिर्देशों का उल्लंघन")
                
                return@withContext Pair(safe, reason)
            } else {
                Log.e(TAG, "API Request failed with status ${response.code}: ${response.message}")
                return@withContext Pair(true, "API एरर (सुरक्षित माना गया)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini check", e)
            return@withContext Pair(true, "नेटवर्क समस्या - स्थानीय रूप से सुरक्षित माना गया")
        }
    }
}
