package com.example.eduplatform.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppSettings {
    var dark by mutableStateOf(true)
    var lang by mutableStateOf("uz")
    var buddyVoice by mutableStateOf(true)
}

fun tr(uz: String, ru: String, en: String): String = uz