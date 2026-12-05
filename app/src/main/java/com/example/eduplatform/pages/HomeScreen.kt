package com.example.eduplatform.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Course
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    db: AppDatabase,
    userName: String,
    onCourseClick: (Course) -> Unit,
    onProfileClick: () -> Unit
) {
    val courses by db.courseDao().getAllCourses().collectAsState(initial = emptyList())
    val lessons by db.courseDao().getAllLessons().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }

    val filtered = if (query.isBlank()) courses else courses.filter {
        it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }
    val lessonHits = if (query.isBlank()) emptyList() else lessons.filter {
        it.title.contains(query, ignoreCase = true)
    }

    val gradients = listOf(
        listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
        listOf(Color(0xFFF093FB), Color(0xFFF5576C)),
        listOf(Color(0xFF4FACFE), Color(0xFF00F2FE)),
        listOf(Color(0xFF43E97B), Color(0xFF38F9D7)),
        listOf(Color(0xFFFA709A), Color(0xFFFEE140))
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fanlar", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onProfileClick) {
                    Text("Profil", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Fan yoki dars qidirish", color = Color(0xFF64748B)) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF00D2FF)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1E293B),
                    unfocusedContainerColor = Color(0xFF1E293B),
                    focusedIndicatorColor = Color(0xFF00D2FF),
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF00D2FF)
                ),
                shape = RoundedCornerShape(16.dp)
            )

            if (courses.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Fanlar yuklanmoqda...", color = Color(0xFF94A3B8), fontSize = 16.sp)
                }
            } else if (filtered.isEmpty() && lessonHits.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Hech narsa topilmadi", color = Color(0xFF94A3B8), fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(filtered) { index, course ->
                        val gradientColors = gradients[index % gradients.size]
                        Card(
                            modifier = Modifier.fillMaxWidth().height(130.dp).shadow(12.dp, RoundedCornerShape(20.dp))
                                .clickable {
                                    scope.launch { db.courseDao().incrementCourseViews(course.id) }
                                    onCourseClick(course)
                                },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Brush.linearGradient(gradientColors)).padding(20.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(course.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Text(course.description, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, maxLines = 2)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        Text("${course.views} ko'rishlar", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (lessonHits.isNotEmpty()) {
                        item {
                            Text("Darslar", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        items(lessonHits) { lesson ->
                            val course = courses.firstOrNull { it.id == lesson.courseId }
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (course != null) onCourseClick(course)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    Text(lesson.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                    Text(course?.title ?: "", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}