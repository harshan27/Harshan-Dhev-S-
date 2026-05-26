package com.example.api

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

object GeminiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    suspend fun parseMealQuery(query: String): List<ParsedFoodItem> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiClient", "API key is empty or default!")
            return@withContext emptyList()
        }

        val url = "$BASE_URL?key=$apiKey"
        val systemInstruction = """
            You are Harshan's Nutritracker AI. Your job is to take a natural language food query of South Indian or other dishes, identify the food items mentioned, estimate standard weights/quantities, and compute their direct health nutritional breakdown.
            Respond strictly in valid JSON format. The response must be a JSON array of objects, each representing an identified food item. Do not wrap the JSON output inside ```json or ``` blocks.
            
            Each object in the array must have the following fields:
            - name (String, e.g. "Idli")
            - nameTamil (String, e.g. "இட்லி")
            - quantity (Double, the parsed quantity, e.g., 2.0 or 200.0)
            - unit (String, e.g., "g", "cup", "piece", "pieces", "serving", "plate")
            - calories (Double, calories in kcal for that quantity)
            - protein (Double)
            - carbs (Double)
            - fats (Double)
            - fiber (Double)
            - sugar (Double)
            - sodium (Double)
            
            Example Input: "2 idlis with sambar"
            Example Output:
            [
              {
                "name": "Idli",
                "nameTamil": "இட்லி",
                "quantity": 2.0,
                "unit": "pieces",
                "calories": 80.0,
                "protein": 2.0,
                "carbs": 16.0,
                "fats": 0.2,
                "fiber": 1.0,
                "sugar": 0.2,
                "sodium": 240.0
              },
              {
                "name": "Sambar",
                "nameTamil": "சாம்பார்",
                "quantity": 1.0,
                "unit": "cup",
                "calories": 110.0,
                "protein": 4.0,
                "carbs": 15.0,
                "fats": 3.5,
                "fiber": 3.0,
                "sugar": 2.0,
                "sodium": 500.0
              }
            ]
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", query)
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstruction)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.2)
            })
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e("GeminiClient", "Unsuccessful response: ${response.code}, body: $errBody")
                    return@withContext emptyList()
                }

                val responseBody = response.body?.string() ?: return@withContext emptyList()
                val responseJson = JSONObject(responseBody)
                val candidates = responseJson.optJSONArray("candidates") ?: return@withContext emptyList()
                if (candidates.length() == 0) return@withContext emptyList()

                val parts = candidates.getJSONObject(0)
                    .optJSONObject("content")
                    ?.optJSONArray("parts") ?: return@withContext emptyList()
                if (parts.length() == 0) return@withContext emptyList()

                val rawText = parts.getJSONObject(0).optString("text")
                if (rawText.isNullOrEmpty()) return@withContext emptyList()

                // Parse the array
                var cleansedText = rawText.trim()
                if (cleansedText.startsWith("```json")) {
                    cleansedText = cleansedText.removePrefix("```json")
                } else if (cleansedText.startsWith("```")) {
                    cleansedText = cleansedText.removePrefix("```")
                }
                if (cleansedText.endsWith("```")) {
                    cleansedText = cleansedText.removeSuffix("```")
                }
                cleansedText = cleansedText.trim()

                val jsonArray = JSONArray(cleansedText)
                val itemList = mutableListOf<ParsedFoodItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    itemList.add(
                        ParsedFoodItem(
                            name = obj.getString("name"),
                            nameTamil = obj.optString("nameTamil", ""),
                            quantity = obj.optDouble("quantity", 1.0),
                            unit = obj.optString("unit", "serving"),
                            calories = obj.optDouble("calories", 0.0),
                            protein = obj.optDouble("protein", 0.0),
                            carbs = obj.optDouble("carbs", 0.0),
                            fats = obj.optDouble("fats", 0.0),
                            fiber = obj.optDouble("fiber", 0.0),
                            sugar = obj.optDouble("sugar", 0.0),
                            sodium = obj.optDouble("sodium", 0.0)
                        )
                    )
                }
                return@withContext itemList
            }
        } catch (e: Exception) {
            Log.e("GeminiClient", "Exception during parsing", e)
            return@withContext emptyList()
        }
    }

    suspend fun suggestMealPlan(userGoal: String, userWeight: Float, extraLogs: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API key is not configured. Please add your GEMINI_API_KEY in the Secrets panel."
        }

        val url = "$BASE_URL?key=$apiKey"
        val prompt = "Based on the user goal '$userGoal', weight ${userWeight}kg, and recent history:\n$extraLogs\nProvide a healthy South Indian daily meal suggestion plan tailored for them. Recommend recipes or items, explain benefits. Format response in clear paragraphs. Include Tamil equivalents where appropriate."

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", "You are Harshan's Nutritracker AI, a professional South Indian nutritionist expert. Provide motivating, informative meal suggestions based on user goals.")
                    })
                })
            })
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext "Unable to reach Harshan's Nutritracker AI advisor. Check Internet or API key settings."
                val responseBody = response.body?.string() ?: return@withContext "Empty response"
                val responseJson = JSONObject(responseBody)
                val candidates = responseJson.optJSONArray("candidates") ?: return@withContext "No suggestions available."
                if (candidates.length() == 0) return@withContext "No suggestions available."

                return@withContext candidates.getJSONObject(0)
                    .optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text") ?: "No suggestions found."
            }
        } catch (e: Exception) {
            return@withContext "Failed to connect to AI advisor: ${e.message}"
        }
    }
}

data class ParsedFoodItem(
    val name: String,
    val nameTamil: String,
    val quantity: Double,
    val unit: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
    val fiber: Double,
    val sugar: Double,
    val sodium: Double
)
