package com.example.eduplatform.data

import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.delay

class GenResult(val lesson: Lesson?, val courseTitle: String, val error: String?)

object LessonGenerator {
    private const val READY_LENGTH = 700
    private const val MIN_NEW_LENGTH = 600

    private val model by lazy {
        GenerativeModel(
            modelName = GeminiConfig.MODEL,
            apiKey = GeminiConfig.API_KEY
        )
    }

    suspend fun ensureReady(db: AppDatabase, lessonId: Int): GenResult {
        val dao = db.courseDao()
        val lesson = dao.getLessonById(lessonId) ?: return GenResult(null, "", "Dars topilmadi")
        val courseTitle = dao.getCourseById(lesson.courseId)?.title ?: ""

        if (lesson.content.length >= READY_LENGTH) {
            return GenResult(lesson, courseTitle, null)
        }

        val facts = dao.getQuestionsByLesson(lessonId).joinToString("\n") { q ->
            val answer = when (q.correctOption) {
                "A" -> q.optionA
                "B" -> q.optionB
                else -> q.optionC
            }
            "- ${q.question} To'g'ri javob: $answer"
        }

        var lastError = "Dars tayyorlanmadi"
        repeat(3) {
            try {
                val response = model.generateContent(buildPrompt(courseTitle, lesson.title, facts))
                val text = clean(response.text ?: "")
                if (text.length >= MIN_NEW_LENGTH) {
                    dao.updateLessonContent(lessonId, text)
                    val fresh = dao.getLessonById(lessonId) ?: lesson
                    return GenResult(fresh, courseTitle, null)
                }
                lastError = "AI juda qisqa javob qaytardi"
            } catch (e: Exception) {
                lastError = e.message ?: "Noma'lum xato"
            }
            delay(1500)
        }
        return GenResult(lesson, courseTitle, lastError)
    }

    private fun clean(text: String): String =
        text.replace(Regex("[*#`]"), "")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()

    private fun buildPrompt(course: String, title: String, facts: String): String = """
Sen tajribali va sabrli o'qituvchisan. "$course" fanidan "$title" mavzusi bo'yicha dars matnini o'zbek tilida yoz.
Talablar:
- 250 dan 350 so'zgacha bo'lsin.
- Oddiy, tushunarli tilda yoz, o'quvchi bu mavzuni birinchi marta o'rganayotgandek tushuntir.
- Tuzilishi: qisqa kirish, asosiy qoidalar yoki g'oyalar, kamida 2 ta aniq misol, qisqa xulosa.
- Abzatslarni bo'sh qator bilan ajrat.
- Sarlavha, ro'yxat belgilari va markdown belgilarini (yulduzcha, panjara, backtick) ishlatma.
- Faqat dars matnini yoz, boshqa gap qo'shma.
Dars oxirida o'quvchi quyidagi savollarga javob bera olishi kerak, shuning uchun bu faktlar matnda aniq tushuntirilsin:
$facts
""".trimIndent()
}