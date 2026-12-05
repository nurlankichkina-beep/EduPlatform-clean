package com.example.eduplatform.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.net.HttpURLConnection
import java.net.URL

class AuthResult(val ok: Boolean, val name: String, val message: String)

object SessionStore {
    private val NAME = stringPreferencesKey("sb_name")
    private val HASH = stringPreferencesKey("sb_hash")

    suspend fun save(context: Context, name: String, hash: String) {
        context.dataStore.edit { p ->
            p[NAME] = name
            p[HASH] = hash
        }
    }

    suspend fun load(context: Context): Pair<String, String>? {
        val p = context.dataStore.data.first()
        val n = p[NAME]
        val h = p[HASH]
        return if (n != null && h != null) n to h else null
    }

    suspend fun clear(context: Context) {
        context.dataStore.edit { p ->
            p.remove(NAME)
            p.remove(HASH)
        }
    }
}

object Backend {
    private const val BASE = "https://igzrooxwhnwoiujkgzmf.supabase.co"
    private const val API_KEY = "sb_publishable_7qlckE4HU7BNLyaLw-Gxng_hpuaFWE8"

    @Volatile
    var session: Pair<String, String>? = null

    @Volatile
    var lastError: String = ""

    fun hash(name: String, password: String): String =
        sha256(name.trim().lowercase() + ":" + password)

    private class Reply(val code: Int, val body: String)

    private suspend fun rpc(fn: String, json: JSONObject): Reply? = withContext(Dispatchers.IO) {
        try {
            val conn = URL("$BASE/rest/v1/rpc/$fn").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("apikey", API_KEY)
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.outputStream.use { it.write(json.toString().toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()
            if (code !in 200..299) lastError = "HTTP $code: ${body.take(200)}"
            Reply(code, body)
        } catch (e: Exception) {
            lastError = e.message ?: "Tarmoq xatosi"
            null
        }
    }

    private fun scalar(body: String): String =
        try {
            (JSONTokener(body).nextValue() as? String) ?: body.trim()
        } catch (e: Exception) {
            body.trim()
        }

    private fun failText(reply: Reply?): String = when {
        reply == null -> "Ulanib bo'lmadi: $lastError"
        reply.code == 404 -> "Supabase'da SQL hali bajarilmagan (funksiya topilmadi)"
        reply.code == 401 || reply.code == 403 -> "Supabase kaliti noto'g'ri yoki ruxsat yo'q"
        else -> "Server xatosi (${reply.code})"
    }

    suspend fun register(context: Context, name: String, password: String): AuthResult {
        val n = name.trim()
        val h = hash(n, password)
        val reply = rpc("app_register", JSONObject().put("p_name", n).put("p_hash", h))
        if (reply == null || reply.code !in 200..299) return AuthResult(false, n, failText(reply))
        return when (scalar(reply.body)) {
            "ok" -> {
                session = n to h
                SessionStore.save(context, n, h)
                AuthResult(true, n, "")
            }
            "exists" -> AuthResult(false, n, "Bu ism band. Boshqa ism tanlang yoki tizimga kiring.")
            "short_name" -> AuthResult(false, n, "Ism kamida 2 ta belgidan iborat bo'lsin")
            else -> AuthResult(false, n, "Kutilmagan javob. Qayta urinib ko'ring.")
        }
    }

    suspend fun login(context: Context, name: String, password: String): AuthResult {
        val n = name.trim()
        val h = hash(n, password)
        val reply = rpc("app_login", JSONObject().put("p_name", n).put("p_hash", h))
        if (reply == null || reply.code !in 200..299) return AuthResult(false, n, failText(reply))
        val answer = scalar(reply.body)
        return if (answer.startsWith("ok:")) {
            val shown = answer.removePrefix("ok:")
            session = shown to h
            SessionStore.save(context, shown, h)
            AuthResult(true, shown, "")
        } else {
            AuthResult(false, n, "Ism yoki parol noto'g'ri")
        }
    }

    suspend fun changePassword(context: Context, name: String, oldPassword: String, newPassword: String): AuthResult {
        val oldHash = hash(name, oldPassword)
        val newHash = hash(name, newPassword)
        val reply = rpc(
            "app_change_password",
            JSONObject().put("p_name", name).put("p_old", oldHash).put("p_new", newHash)
        )
        if (reply == null || reply.code !in 200..299) return AuthResult(false, name, failText(reply))
        return if (scalar(reply.body) == "true") {
            session = name to newHash
            SessionStore.save(context, name, newHash)
            AuthResult(true, name, "")
        } else {
            AuthResult(false, name, "Eski parol noto'g'ri")
        }
    }

    suspend fun signOut(context: Context) {
        session = null
        SessionStore.clear(context)
    }

    internal suspend fun submitPoints(points: Int): Boolean {
        val s = session ?: return false
        val reply = rpc(
            "app_submit",
            JSONObject().put("p_name", s.first).put("p_hash", s.second).put("p_points", points)
        )
        return reply != null && reply.code in 200..299 && scalar(reply.body) == "true"
    }

    internal suspend fun topList(limit: Int): List<Pair<String, Int>>? {
        val reply = rpc("app_top", JSONObject().put("p_limit", limit))
        if (reply == null || reply.code !in 200..299) return null
        return try {
            val arr = JSONArray(reply.body)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                o.getString("name") to o.getInt("points")
            }
        } catch (e: Exception) {
            lastError = "Javobni o'qib bo'lmadi"
            null
        }
    }
}

object Leaderboard {
    suspend fun submit(name: String, points: Int): Boolean = Backend.submitPoints(points)

    suspend fun top(limit: Int = 20): List<Pair<String, Int>>? = Backend.topList(limit)
}