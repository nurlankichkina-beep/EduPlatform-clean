package com.example.eduplatform.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Buddy
import com.example.eduplatform.data.AiHelper
import com.example.eduplatform.data.WrongStore
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

private class QuizItem(val id: Int, val question: String, val options: List<String>, val correctIndex: Int)

@Composable
fun TestScreen(
    db: AppDatabase,
    courseId: Int,
    userName: String,
    onResult: (score: Int, total: Int) -> Unit,
    onBackToCourse: () -> Unit,
    onBack: () -> Unit
) {
    var items by remember { mutableStateOf<List<QuizItem>>(emptyList()) }
    var attempt by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showResult by remember { mutableStateOf(false) }
    var explanation by remember { mutableStateOf<String?>(null) }
    var explaining by remember { mutableStateOf(false) }
    var courseTitle by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(courseId, attempt) {
        isLoading = true
        val dao = db.courseDao()
        courseTitle = dao.getCourseById(courseId)?.title ?: ""
        val lessons = dao.getLessonsOnce(courseId)
        val picked = lessons.mapNotNull { lesson -> dao.getQuestionsByLesson(lesson.id).randomOrNull() }
        items = picked.map { q ->
            val correctText = when (q.correctOption) {
                "A" -> q.optionA
                "B" -> q.optionB
                else -> q.optionC
            }
            val mixed = listOf(q.optionA, q.optionB, q.optionC).shuffled()
            QuizItem(q.id, q.question, mixed, mixed.indexOf(correctText).coerceAtLeast(0))
        }.shuffled()
        currentIndex = 0
        score = 0
        selected = null
        showResult = false
        isLoading = false
    }

    LaunchedEffect(showResult) {
        if (showResult) {
            onResult(score, items.size)
            Buddy.finish(score, items.size)
        }
    }

    val total = items.size
    val needed = (total * 80 + 99) / 100
    val passed = total > 0 && score >= needed

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Text("Fan testi", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF00D2FF))
                }

                items.isEmpty() -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Bu fan uchun test savollari topilmadi.",
                        color = Color(0xFF94A3B8),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }

                showResult -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(15.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFF00D2FF)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (passed) "Tabriklaymiz!" else "Yana urinib ko'ring",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "$score / $total",
                                color = if (passed) Color(0xFF22C55E) else Color(0xFFEF4444),
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("to'g'ri javob", color = Color(0xFF94A3B8), fontSize = 16.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (passed) {
                                    "Fan testidan muvaffaqiyatli o'tdingiz"
                                } else {
                                    "O'tish uchun kamida $needed ta to'g'ri javob kerak. Darslarni takrorlab, qayta urinib ko'ring."
                                },
                                color = Color(0xFFCBD5E1),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    if (passed) {
                        CertificateButton(userName, courseTitle, score, total)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onBackToCourse,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00D2FF),
                                contentColor = Color(0xFF0F172A)
                            )
                        ) {
                            Text("Fanga qaytish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { attempt++ },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00D2FF),
                                contentColor = Color(0xFF0F172A)
                            )
                        ) {
                            Text("Qayta urinish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onBackToCourse,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Darslarga qaytish", color = Color(0xFF00D2FF), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> {
                    val item = items[currentIndex]
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Savol ${currentIndex + 1} / $total",
                                color = Color(0xFF00D2FF),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "To'g'ri: $score (kerak: $needed)",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF00D2FF),
                            trackColor = Color(0xFF334155)
                        )
                        Spacer(Modifier.height(28.dp))
                        Text(
                            item.question,
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 29.sp
                        )
                        Spacer(Modifier.height(24.dp))

                        item.options.forEachIndexed { index, text ->
                            val container = when {
                                selected == null -> Color(0xFF1E293B)
                                index == item.correctIndex -> Color(0xFF166534)
                                index == selected -> Color(0xFF991B1B)
                                else -> Color(0xFF1E293B)
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable(enabled = selected == null) {
                                        selected = index
                                        if (index == item.correctIndex) {
                                            score++
                                            Buddy.praise()
                                            scope.launch { WrongStore.remove(context, userName, item.id) }
                                        } else {
                                            Buddy.encourage()
                                            scope.launch { WrongStore.add(context, userName, item.id) }
                                            explanation = null
                                            explaining = true
                                            scope.launch {
                                                explanation = AiHelper.explain(
                                                    item.question,
                                                    item.options[item.correctIndex],
                                                    item.options[index]
                                                )
                                                explaining = false
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = container)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF0F172A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "ABC"[index].toString(),
                                            color = Color(0xFF00D2FF),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Text(text, color = Color.White, fontSize = 16.sp)
                                }
                            }
                        }

                        if (selected != null && selected != item.correctIndex) {
                            Spacer(Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Nega bunday?", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    if (explaining) {
                                        CircularProgressIndicator(color = Color(0xFF00D2FF), modifier = Modifier.size(20.dp))
                                    } else {
                                        Text(explanation ?: "", color = Color(0xFFCBD5E1), fontSize = 14.sp)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        if (selected != null) {
                            Button(
                                onClick = {
                                    if (currentIndex < total - 1) {
                                        currentIndex++
                                        selected = null
                                        explanation = null
                                        explaining = false
                                    } else {
                                        showResult = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF00D2FF),
                                    contentColor = Color(0xFF0F172A)
                                )
                            ) {
                                Text(
                                    if (currentIndex < total - 1) "Keyingisi" else "Natijani ko'rish",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}