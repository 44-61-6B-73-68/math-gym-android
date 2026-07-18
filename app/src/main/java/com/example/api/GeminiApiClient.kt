package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun getCoachFeedback(prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Please configure your GEMINI_API_KEY in your local .env file to get detailed AI coaching. Here is a local insight:\n\nReview your mathematical accuracy in speed rounds. Focus on practicing expected values and option Greek relationships, as they are crucial for interview success."
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(
                            text = "You are an elite mathitative finance coach. " +
                                    "Analyze the user's mistakes or profile and give a brief, highly tactical, professional tip " +
                                    "(2-3 sentences max) on how to think like a math. Keep it mathematically elegant, crisp, " +
                                    "and encouraging. No formatting noise.\n\nUser Profile & Mistakes:\n$prompt"
                        )
                    )
                )
            )
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Excellent progress! Focus on risk metrics like VaR and expected shortfall under fat-tailed distributions to improve decision speed."
        } catch (e: Exception) {
            "Keep pushing! maths think in probability. Review standard option strategies (Butterfly, Iron Condor) and study mental math estimation tricks."
        }
    }
    suspend fun getDailyMathHack(seed: Long): Pair<String, String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return Pair("Mental Math Trick", "To multiply by 11: Add the digits. Example: 45 * 11 -> 4 + 5 = 9 -> 495.")
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(
                            text = "Generate a single mathematical shortcut or mental math trick. Format exactly as 'Title: <title>\nBody: <body>'. Keep the body very brief and actionable (2 sentences max). Day identifier for variation: $seed"
                        )
                    )
                )
            )
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            val titleMatch = Regex("Title:\\s*(.+)").find(text)
            val bodyMatch = Regex("Body:\\s*(.+)").find(text)
            
            val title = titleMatch?.groupValues?.get(1) ?: "Math Insight"
            val body = bodyMatch?.groupValues?.get(1) ?: "Consistency is key in mental math."
            Pair(title, body)
        } catch (e: Exception) {
            Pair("Math Insight", "Practice your basic arithmetic daily to stay sharp.")
        }
    }
}
