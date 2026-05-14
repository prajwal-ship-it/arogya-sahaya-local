package com.arogyasahaya.local.service

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class GeminiService {

    // On Android, environment variables are not accessible via System.getenv.
    // Consider using BuildConfig or a secure way to store your API key.
    private val apiKey = "" 
    
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun getHealthInsight(
        age: Int,
        conditions: String,
        bpReadings: List<Pair<Int, Int>>
    ): String {
        if (apiKey.isBlank()) {
            return "Gemini API Key is not set. Please check environment variables."
        }

        val readingString = bpReadings.joinToString(", ") { "${it.first}/${it.second}" }
        
        val prompt = """
            The patient is $age years old with $conditions. 
            Their last 7 days of blood pressure readings are: $readingString. 
            In 2 simple sentences, tell them if this is normal or concerning, and give one actionable tip. 
            Use simple language a rural elderly Indian person can understand. 
            Do not use medical jargon.
        """.trimIndent()

        return try {
            val response = model.generateContent(
                content {
                    text(prompt)
                }
            )
            response.text ?: "Could not generate insight."
        } catch (e: Exception) {
            "An error occurred: ${e.message}"
        }
    }

    suspend fun readPrescription(image: android.graphics.Bitmap): String {
        if (apiKey.isBlank()) return "API Key missing"

        val prompt = """
            This is a doctor's prescription from India. Extract all medicines listed. 
            For each medicine return: medicine name, dosage (e.g. 500mg), and timing (Morning/Afternoon/Night). 
            Return ONLY a JSON array like: [{"name":"", "dosage":"", "timing":""}]. 
            If you cannot read a medicine clearly, skip it.
        """.trimIndent()

        return try {
            val response = model.generateContent(
                content {
                    image(image)
                    text(prompt)
                }
            )
            response.text ?: "[]"
        } catch (e: Exception) {
            "[]"
        }
    }
}
