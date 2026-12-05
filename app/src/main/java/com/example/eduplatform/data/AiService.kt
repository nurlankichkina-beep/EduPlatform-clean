package com.example.eduplatform.data

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class AiService {
    private val model = GenerativeModel(
        modelName = GeminiConfig.MODEL,
        apiKey = GeminiConfig.API_KEY,
        systemInstruction = content {
            text(
                "Sen EduPlatform o'quv ilovasining do'stona yordamchisisan. " +
                        "Har doim o'zbek tilida, qisqa va tushunarli javob ber, ko'pi bilan 4-5 gap. " +
                        "Markdown belgilarini (yulduzcha, panjara) ishlatma, javobing ovoz bilan o'qiladi."
            )
        }
    )

    private val chatHistory = mutableListOf<Pair<String, Boolean>>()

    suspend fun askAi(question: String): String {
        chatHistory.add(question to true)

        return try {
            val contents = chatHistory.takeLast(10).map { (textMsg, isUser) ->
                content(role = if (isUser) "user" else "model") {
                    text(textMsg)
                }
            }

            val response = model.generateContent(*contents.toTypedArray())
            val answer = response.text ?: "Kechirasiz, javob topa olmadim."

            chatHistory.add(answer to false)
            answer
        } catch (e: Exception) {
            chatHistory.removeLastOrNull()
            "Xatolik yuz berdi: ${e.message}"
        }
    }

    fun clearHistory() {
        chatHistory.clear()
    }
}