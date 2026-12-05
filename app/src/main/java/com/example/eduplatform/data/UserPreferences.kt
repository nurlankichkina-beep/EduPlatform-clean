package com.example.eduplatform.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_PASSWORD = stringPreferencesKey("user_password")
    private val DARK_MODE = booleanPreferencesKey("dark_mode")
    private val LANGUAGE = stringPreferencesKey("language")

    suspend fun saveUser(name: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[USER_PASSWORD] = password
        }
    }

    fun getUser() = context.dataStore.data.map { prefs ->
        val name = prefs[USER_NAME]
        val password = prefs[USER_PASSWORD]
        if (name != null && password != null) Pair(name, password) else null
    }

    suspend fun clear() {
        context.dataStore.edit { prefs ->
            prefs.remove(USER_NAME)
            prefs.remove(USER_PASSWORD)
        }
    }

    suspend fun saveSettings(dark: Boolean, lang: String) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE] = dark
            prefs[LANGUAGE] = lang
        }
    }

    fun getSettings() = context.dataStore.data.map { prefs ->
        Pair(prefs[DARK_MODE] ?: true, prefs[LANGUAGE] ?: "uz")
    }
}