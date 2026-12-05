package com.example.eduplatform.pages

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Lesson
import com.example.eduplatform.data.isPassed
import com.example.eduplatform.data.FavStore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import kotlinx.coroutines.launch

@Composable
fun CourseDetailScreen(
    db: AppDatabase,
    courseId: Int,
    courseTitle: String,
    userName: String,
    onLessonClick: (Lesson) -> Unit,
    onStartTest: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dao = db.courseDao()
    val lessons by dao.getLessonsByCourse(courseId).collectAsState(initial = emptyList())
    val done by dao.getDone(userName).collectAsState(initial = emptyList())
    val tests by dao.getTests(userName).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val favs by FavStore.flow(context, userName).collectAsState(initial = emptySet())

    val doneIds = done.map { it.lessonId }.toSet()
    val doneCount = lessons.count { it.id in doneIds }
    val percent = if (lessons.isEmpty()) 0 else doneCount * 100 / lessons.size
    val allDone = lessons.isNotEmpty() && doneCount == lessons.size
    val testResult = tests.firstOrNull { it.courseId == courseId }
    val needed = (lessons.size * 80 + 99) / 100

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Text(courseTitle, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF))))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Kurs darsliklari", color = Color(0xFF0F172A), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$doneCount / ${lessons.size} dars tugatildi",
                        color = Color(0xFF0F172A).copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF0F172A),
                        trackColor = Color.White.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (lessons.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Darslar mavjud emas. Iltimos, kuting...", color = Color(0xFF94A3B8))
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(lessons) { index, lesson ->
                        val isDone = lesson.id in doneIds
                        val unlocked = index == 0 || lessons[index - 1].id in doneIds

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (unlocked) 1f else 0.55f)
                                .shadow(8.dp, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (unlocked) {
                                        onLessonClick(lesson)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Avval oldingi darsni tugating",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (unlocked) {
                                                Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))
                                            } else {
                                                Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lesson.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        when {
                                            isDone -> "Tugatilgan"
                                            unlocked -> "Darsni o'qish"
                                            else -> "Oldingi darsni tugating"
                                        },
                                        color = if (isDone) Color(0xFF22C55E) else Color(0xFF94A3B8),
                                        fontSize = 12.sp
                                    )
                                }
                                if (unlocked) {
                                    IconButton(onClick = {
                                        scope.launch { FavStore.toggle(context, userName, lesson.id) }
                                    }) {
                                        Icon(
                                            if (lesson.id in favs) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = null,
                                            tint = if (lesson.id in favs) Color(0xFFF472B6) else Color(0xFF94A3B8)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = when {
                                        isDone -> Icons.Default.CheckCircle
                                        unlocked -> Icons.Default.PlayArrow
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isDone -> Color(0xFF22C55E)
                                        unlocked -> Color(0xFF00D2FF)
                                        else -> Color(0xFF94A3B8)
                                    },
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (allDone) 1f else 0.55f)
                                .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFF00D2FF))
                                .clickable {
                                    if (allDone) {
                                        onStartTest()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Avval hamma darsni tugating: $doneCount / ${lessons.size}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (allDone) {
                                                Brush.linearGradient(listOf(Color(0xFFFACC15), Color(0xFFF97316)))
                                            } else {
                                                Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (allDone) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Fan testi", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        when {
                                            !allDone -> "Hamma darsni tugating: $doneCount / ${lessons.size}"
                                            testResult == null -> "${lessons.size} ta savol, o'tish uchun $needed ta to'g'ri javob kerak"
                                            testResult.isPassed() -> "O'tdingiz: ${testResult.score} / ${testResult.total}"
                                            else -> "Oxirgi natija: ${testResult.score} / ${testResult.total}. Qayta topshiring"
                                        },
                                        color = when {
                                            testResult != null && testResult.isPassed() -> Color(0xFF22C55E)
                                            else -> Color(0xFF94A3B8)
                                        },
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        if (testResult != null && testResult.isPassed()) {
                            CertificateButton(userName, courseTitle, testResult.score, testResult.total)
                        }
                    }
                }
            }
        }
    }
}