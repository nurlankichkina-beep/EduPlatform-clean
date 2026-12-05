package com.example.eduplatform.pages

import androidx.compose.foundation.background
import com.example.eduplatform.data.isPassed
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.platform.LocalContext
import com.example.eduplatform.data.Points
import com.example.eduplatform.data.Streak
import com.example.eduplatform.data.WrongStore
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Course
import com.example.eduplatform.data.User

@Composable
fun DashboardScreen(db: AppDatabase, user: User, navController: NavController) {
    val dao = db.courseDao()
    val courses by dao.getAllCourses().collectAsState(initial = emptyList())
    val lessons by dao.getAllLessons().collectAsState(initial = emptyList())
    val doneLessons by dao.getDone(user.name).collectAsState(initial = emptyList())
    val tests by dao.getTests(user.name).collectAsState(initial = emptyList())
    val progress = tests
    val context = LocalContext.current
    val streak by Streak.current(context, user.name).collectAsState(initial = 0)
    val wrongIds by WrongStore.flow(context, user.name).collectAsState(initial = emptySet())
    val points = Points.calc(doneLessons, tests)

    val passedIds = doneLessons.map { it.lessonId }.toSet()
    val passedCount = lessons.count { it.id in passedIds }
    val overall = if (lessons.isEmpty()) 0 else passedCount * 100 / lessons.size
    val average = if (tests.isEmpty()) 0 else tests.sumOf { it.score * 100 / it.total.coerceAtLeast(1) } / tests.size
    val nextLesson = lessons.firstOrNull { it.id !in passedIds }
    val nextCourse = courses.firstOrNull { it.id == nextLesson?.courseId }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A)),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.name.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Salom, ${user.name}!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Bugun nimani o'rganamiz?", color = Color(0xFF94A3B8), fontSize = 14.sp)
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(15.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFF00D2FF)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF))))
                        .padding(22.dp)
                ) {
                    Column {
                        Text("Umumiy progress", color = Color(0xFF0F172A), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("$overall% bajarildi", color = Color(0xFF0F172A), fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { overall / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF0F172A),
                            trackColor = Color.White.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "$passedCount / ${lessons.size} dars o'zlashtirildi",
                            color = Color(0xFF0F172A).copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), "$passedCount", "Darslar")
                StatCard(Modifier.weight(1f), "${progress.size}", "Testlar")
                StatCard(Modifier.weight(1f), "$average%", "O'rtacha")
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), "\uD83D\uDD25 $streak", "Kunlik seriya")
                StatCard(Modifier.weight(1f), "$points", "Ball")
            }
        }

        if (wrongIds.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("review") },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFFACC15), Color(0xFFF97316)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Xatolar ustida ishlash", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("${wrongIds.size} ta savolni takrorlang", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        if (nextLesson != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("lesson/${nextLesson.id}") },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Davom ettirish", color = Color(0xFF00D2FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                nextLesson.title,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(nextCourse?.title ?: "", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Fanlar", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        items(courses) { course ->
            val courseLessons = lessons.filter { it.courseId == course.id }
            val coursePassed = courseLessons.count { it.id in passedIds }
            val percent = if (courseLessons.isEmpty()) 0 else coursePassed * 100 / courseLessons.size
            SubjectCard(course = course, lessonCount = courseLessons.size, percent = percent) {
                navController.navigate("course/${course.id}")
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = Color(0xFF00D2FF), fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
    }
}

private fun iconFor(title: String): ImageVector = when {
    title.contains("Matem") -> Icons.Default.Calculate
    title.contains("Kotlin") -> Icons.Default.Code
    title.contains("Ingliz") -> Icons.Default.Language
    title.contains("Fizika") -> Icons.Default.Science
    title.contains("Informatika") -> Icons.Default.Computer
    title.contains("Biolog") -> Icons.Default.Eco
    else -> Icons.Default.School
}

@Composable
fun SubjectCard(course: Course, lessonCount: Int, percent: Int, onClick: () -> Unit) {
    val gradients = listOf(
        listOf(Color(0xFF43E97B), Color(0xFF38F9D7)),
        listOf(Color(0xFFFA709A), Color(0xFFFEE140)),
        listOf(Color(0xFF4FACFE), Color(0xFF00F2FE)),
        listOf(Color(0xFFF093FB), Color(0xFFF5576C)),
        listOf(Color(0xFF667EEA), Color(0xFF764BA2))
    )
    val gradientColors = gradients[course.id % gradients.size]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconFor(course.title), contentDescription = null, tint = Color.White)
                }
                Column {
                    Text(
                        course.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("$lessonCount dars", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("$percent%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}