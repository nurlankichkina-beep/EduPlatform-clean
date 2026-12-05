package com.example.eduplatform.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone

object Streak {
    private fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    private fun lastKey(user: String) = longPreferencesKey("streak_last_$user")
    private fun countKey(user: String) = intPreferencesKey("streak_count_$user")

    suspend fun touch(context: Context, user: String) {
        if (user.isBlank()) return
        val day = today()
        context.dataStore.edit { p ->
            val last = p[lastKey(user)] ?: -1L
            val count = p[countKey(user)] ?: 0
            if (last == day) {
            } else if (last == day - 1) {
                p[countKey(user)] = count + 1
                p[lastKey(user)] = day
            } else {
                p[countKey(user)] = 1
                p[lastKey(user)] = day
            }
        }
    }

    fun current(context: Context, user: String): Flow<Int> =
        context.dataStore.data.map { p ->
            val last = p[lastKey(user)] ?: -1L
            val count = p[countKey(user)] ?: 0
            val day = today()
            if (last == day || last == day - 1) count else 0
        }
}

class IdSetStore(private val prefix: String) {
    private fun key(user: String) = stringSetPreferencesKey("${prefix}_$user")

    fun flow(context: Context, user: String): Flow<Set<Int>> =
        context.dataStore.data.map { p ->
            (p[key(user)] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
        }

    suspend fun add(context: Context, user: String, id: Int) {
        context.dataStore.edit { p -> p[key(user)] = (p[key(user)] ?: emptySet()) + id.toString() }
    }

    suspend fun remove(context: Context, user: String, id: Int) {
        context.dataStore.edit { p -> p[key(user)] = (p[key(user)] ?: emptySet()) - id.toString() }
    }

    suspend fun toggle(context: Context, user: String, id: Int) {
        context.dataStore.edit { p ->
            val cur = p[key(user)] ?: emptySet()
            val s = id.toString()
            p[key(user)] = if (s in cur) cur - s else cur + s
        }
    }
}

val WrongStore = IdSetStore("wrong")
val FavStore = IdSetStore("fav")

object Points {
    fun calc(done: List<LessonDone>, tests: List<CourseTestResult>): Int =
        done.size * 10 + tests.sumOf { it.score * 5 } + tests.count { it.isPassed() } * 50

    fun level(points: Int): Int = points / 100 + 1
}

class AppBadge(val title: String, val description: String, val unlocked: Boolean)

object Badges {
    fun build(
        doneCount: Int,
        tests: List<CourseTestResult>,
        streak: Int,
        courseCompleted: Boolean,
        points: Int
    ): List<AppBadge> = listOf(
        AppBadge("Birinchi qadam", "Birinchi darsni tugating", doneCount >= 1),
        AppBadge("Tirishqoq", "5 ta darsni tugating", doneCount >= 5),
        AppBadge("Bilimdon", "15 ta darsni tugating", doneCount >= 15),
        AppBadge("Fan egasi", "Bitta fanning hamma darsini tugating", courseCompleted),
        AppBadge("Test g'olibi", "Fan testidan o'ting", tests.any { it.isPassed() }),
        AppBadge("A'lochi", "Fan testida 100% natija oling", tests.any { it.total > 0 && it.score == it.total }),
        AppBadge("3 kunlik seriya", "Ketma-ket 3 kun dars o'qing", streak >= 3),
        AppBadge("Haftalik seriya", "Ketma-ket 7 kun dars o'qing", streak >= 7),
        AppBadge("100 ball", "100 ball to'plang", points >= 100),
        AppBadge("500 ball", "500 ball to'plang", points >= 500)
    )
}

object Gamification {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun sync(db: AppDatabase, user: String) {
        val dao = db.courseDao()
        val points = Points.calc(dao.getDone(user).first(), dao.getTests(user).first())
        Leaderboard.submit(user, points)
    }

    fun syncAsync(db: AppDatabase, user: String) {
        scope.launch {
            try {
                sync(db, user)
            } catch (e: Exception) {
            }
        }
    }
}