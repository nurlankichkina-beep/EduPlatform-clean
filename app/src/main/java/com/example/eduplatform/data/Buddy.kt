package com.example.eduplatform.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Emotion(val icon: ImageVector, val c1: Color, val c2: Color) {
    HAPPY(Icons.Default.SentimentVerySatisfied, Color(0xFF00D2FF), Color(0xFF007BFF)),
    LOVE(Icons.Default.Favorite, Color(0xFFF472B6), Color(0xFFE11D48)),
    EXCITED(Icons.Default.EmojiEvents, Color(0xFFFACC15), Color(0xFFF97316)),
    SURPRISED(Icons.Default.Star, Color(0xFFA78BFA), Color(0xFF7C3AED)),
    SAD(Icons.Default.SentimentDissatisfied, Color(0xFF60A5FA), Color(0xFF4F46E5)),
    SLEEPY(Icons.Default.NightsStay, Color(0xFF818CF8), Color(0xFF4338CA)),
    THINKING(Icons.Default.SentimentNeutral, Color(0xFF94A3B8), Color(0xFF475569))
}

object Buddy {
    var emotion by mutableStateOf(Emotion.HAPPY)
        private set

    var message by mutableStateOf<String?>(null)

    var tick by mutableIntStateOf(0)
        private set

    private val greeted = mutableSetOf<Int>()

    private val praises = listOf(
        Emotion.EXCITED to "Ajoyib! To'g'ri topding!",
        Emotion.HAPPY to "Barakalla! Davom et!",
        Emotion.SURPRISED to "Voy, qoyil! Juda a'lo!",
        Emotion.LOVE to "Zo'r ketyapsan, men sen bilan faxrlanaman!",
        Emotion.HAPPY to "Juda yaxshi! Shunday davom et!",
        Emotion.EXCITED to "A'lo! Sen buni uddalading!"
    )

    private val encouragements = listOf(
        Emotion.SAD to "Mayli, xato qilish normal. Endi to'g'ri ishla!",
        Emotion.THINKING to "Hechqisi yo'q! Keyingisini albatta topasan!",
        Emotion.SAD to "Xato qilmasdan o'rganib bo'lmaydi. Endi to'g'ri ishla!",
        Emotion.THINKING to "Bo'sh kelma, yana urinib ko'r. Sen uddalaysan!",
        Emotion.HAPPY to "Xafa bo'lma, keyingi savolda to'g'ri javob berasan!"
    )

    private val taps = listOf(
        Emotion.HAPPY to "Salom! Men sening o'quv yordamchingman.",
        Emotion.LOVE to "Seni ko'rib juda xursandman!",
        Emotion.EXCITED to "Bugun ham yangi narsa o'rganamizmi?",
        Emotion.SURPRISED to "Voy, meni bosding! Nima gap?",
        Emotion.SLEEPY to "Zzz... voy, uxlab qolibman.",
        Emotion.THINKING to "Hmm, bugun qaysi fanni o'qiymiz?"
    )

    private val idles = listOf(
        Emotion.HAPPY to "Bugun yangi dars o'qib ko'ramizmi?",
        Emotion.LOVE to "Sen juda tirishqoq o'quvchisan!",
        Emotion.EXCITED to "Har kuni bitta dars, katta natija!",
        Emotion.SLEEPY to "Ko'zing charchasa, biroz dam ol.",
        Emotion.THINKING to "Savoling bo'lsa, AI bo'limida so'rab ko'r.",
        Emotion.HAPPY to "Bir stakan suv ichib olishni unutma!"
    )

    fun say(newEmotion: Emotion, text: String, speak: Boolean = true) {
        emotion = newEmotion
        message = text
        tick++
        if (speak && AppSettings.buddyVoice && !Voice.chatActive) {
            Voice.speak(text)
        }
    }

    fun praise() {
        val item = praises.random()
        say(item.first, item.second)
    }

    fun encourage() {
        val item = encouragements.random()
        say(item.first, item.second)
    }

    fun tap() {
        val item = taps.random()
        say(item.first, item.second)
    }

    fun idle() {
        val item = idles.random()
        say(item.first, item.second)
    }

    fun lessonStart(lessonId: Int, title: String) {
        if (greeted.add(lessonId)) {
            say(Emotion.THINKING, "Keling, $title mavzusini o'rganamiz. Diqqat bilan o'qi!")
        }
    }

    fun allLessonsDone() {
        say(Emotion.EXCITED, "Barakalla! Hamma darsni tugatding, endi fan testiga tayyorlan!")
    }

    fun finish(score: Int, total: Int) {
        val passed = total > 0 && score * 100 >= 80 * total
        if (passed) {
            say(Emotion.EXCITED, "Tabriklayman! Fan testidan o'tding, sen zo'rsan!")
        } else {
            say(Emotion.SAD, "Mayli, bu safar bo'lmadi. Darslarni takrorlab, yana urinib ko'r. Sen uddalaysan!")
        }
    }
}