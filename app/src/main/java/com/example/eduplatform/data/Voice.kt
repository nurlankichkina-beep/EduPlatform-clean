package com.example.eduplatform.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

object Voice {
    private var appContext: Context? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var recognizer: SpeechRecognizer? = null
    private var onFinished: (() -> Unit)? = null
    private val handler = Handler(Looper.getMainLooper())

    var isSpeaking by mutableStateOf(false)
        private set

    var isListening by mutableStateOf(false)
        private set

    var chatActive by mutableStateOf(false)

    fun init(context: Context) {
        if (tts != null) return
        val app = context.applicationContext
        appContext = app
        tts = TextToSpeech(app) { status ->
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val result = engine.setLanguage(Locale("uz", "UZ"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale("tr", "TR"))
                }
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        handler.post { isSpeaking = true }
                    }

                    override fun onDone(utteranceId: String?) {
                        handler.post { finishSpeaking() }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        handler.post { finishSpeaking() }
                    }
                })
                ttsReady = true
            }
        }
    }

    private fun finishSpeaking() {
        isSpeaking = false
        val callback = onFinished
        onFinished = null
        callback?.invoke()
    }

    fun speak(text: String, finished: (() -> Unit)? = null) {
        val engine = tts
        if (engine == null || !ttsReady) {
            finished?.invoke()
            return
        }
        val clean = text.replace(Regex("[*#`_]"), "").take(3500)
        onFinished = finished
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "u" + System.nanoTime())
    }

    fun stopSpeaking() {
        tts?.stop()
        isSpeaking = false
        onFinished = null
    }

    fun startListening(onResult: (String) -> Unit, onFailed: () -> Unit) {
        listen("uz-UZ", true, onResult, onFailed)
    }

    private fun listen(language: String?, retry: Boolean, onResult: (String) -> Unit, onFailed: () -> Unit) {
        val app = appContext
        if (app == null || !SpeechRecognizer.isRecognitionAvailable(app)) {
            onFailed()
            return
        }
        stopSpeaking()
        recognizer?.destroy()
        val sr = SpeechRecognizer.createSpeechRecognizer(app)
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                if (retry && (error == 12 || error == 13)) {
                    listen(null, false, onResult, onFailed)
                } else {
                    onFailed()
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (text.isNullOrBlank()) onFailed() else onResult(text)
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            if (language != null) putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        sr.startListening(intent)
    }

    fun stopListening() {
        recognizer?.cancel()
        isListening = false
    }
}