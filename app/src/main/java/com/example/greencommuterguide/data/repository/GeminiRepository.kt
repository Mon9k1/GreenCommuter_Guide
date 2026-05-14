package com.example.greencommuterguide.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class GeminiRepository(apiKey: String) {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun getEcoTips(prompt: String): String? {
        return try {
            val response = generativeModel.generateContent(prompt)
            response.text
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getCyclingRouteAdvice(start: String, end: String): String? {
        val prompt = "Give me eco-friendly cycling route advice from $start to $end. Include estimated CO2 savings compared to a car."
        return getEcoTips(prompt)
    }
}
