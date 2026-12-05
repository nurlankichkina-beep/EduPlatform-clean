package com.example.eduplatform.data

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

object AiHelper {
    private val model by lazy {
        GenerativeModel(
            modelName = GeminiConfig.MODEL,
            apiKey = GeminiConfig.API_KEY,
            systemInstruction = content {
                text(
                    "Sen EduPlatform o'quv ilovasining do'stona o'qituvchisisan. " +
                            "Faqat o'zbek tilida, sodda va qisqa javob ber. " +
                            "Markdown belgilarini (yulduzcha, panjara, backtick) ishlatma."
                )
            }
        )
    }

    private fun clean(text: String): String =
        text.replace(Regex("[*#`]"), "").replace(Regex("\n{3,}"), "\n\n").trim()

    private fun friendly(e: Exception): String {
        val msg = e.message ?: ""
        return if (msg.contains("429") || msg.contains("quota", true) || msg.contains("exhausted", true)) {
            "AI hozir band (so'rovlar limiti tugadi). Bir daqiqadan keyin qayta urinib ko'ring."
        } else {
            "AI javob bera olmadi. Internetni tekshiring."
        }
    }

    suspend fun explain(question: String, correct: String, chosen: String): String = try {
        val prompt = "Savol: $question\n" +
                "To'g'ri javob: $correct\n" +
                "O'quvchi tanlagan javob: $chosen\n" +
                "Nima uchun to'g'ri javob aynan shu ekanini va nega tanlangan javob xato ekanini 2-3 gapda sodda tushuntir."
        clean(model.generateContent(prompt).text ?: "Tushuntirish topilmadi.")
    } catch (e: Exception) {
        friendly(e)
    }

    suspend fun askAboutLesson(title: String, content: String, question: String): String = try {
        val prompt = "Dars mavzusi: $title\n" +
                "Dars matni: ${content.take(3000)}\n" +
                "O'quvchining savoli: $question\n" +
                "Avvalo shu dars matniga tayanib, 3-5 gapda tushunarli javob ber."
        clean(model.generateContent(prompt).text ?: "Javob topilmadi.")
    } catch (e: Exception) {
        friendly(e)
    }
}