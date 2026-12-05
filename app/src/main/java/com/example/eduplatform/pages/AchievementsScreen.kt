package com.example.eduplatform.pages

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Backend
import com.example.eduplatform.data.Badges
import com.example.eduplatform.data.FavStore
import com.example.eduplatform.data.Leaderboard
import com.example.eduplatform.data.Points
import com.example.eduplatform.data.Streak
import com.example.eduplatform.data.User
import kotlinx.coroutines.launch

@Composable
fun AchievementsScreen(
    db: AppDatabase,
    user: User,
    onLessonClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val dao = db.courseDao()
    val scope = rememberCoroutineScope()

    val lessons by dao.getAllLessons().collectAsState(initial = emptyList())
    val done by dao.getDone(user.name).collectAsState(initial = emptyList())
    val tests by dao.getTests(user.name).collectAsState(initial = emptyList())
    val streak by Streak.current(context, user.name).collectAsState(initial = 0)
    val favIds by FavStore.flow(context, user.name).collectAsState(initial = emptySet())

    val doneIds = done.map { it.lessonId }.toSet()
    val points = Points.calc(done, tests)
    val courseCompleted = lessons.groupBy { it.courseId }
        .any { entry -> entry.value.isNotEmpty() && entry.value.all { it.id in doneIds } }
    val badges = Badges.build(done.size, tests, streak, courseCompleted, points)

    var tab by remember { mutableIntStateOf(0) }
    var board by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    var boardLoading by remember { mutableStateOf(false) }
    var boardError by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }

    LaunchedEffect(tab, reload) {
        if (tab == 1) {
            boardLoading = true
            boardError = false
            Leaderboard.submit(user.name, points)
            val top = Leaderboard.top()
            board = top
            boardError = top == null
            boardLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF))))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Ball", color = Color(0xFF0F172A), fontSize = 14.sp)
                    Text("$points", color = Color(0xFF0F172A), fontSize = 34.sp, fontWeight = FontWeight.Black)
                    Text("Daraja ${Points.level(points)}", color = Color(0xFF0F172A), fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Seriya", color = Color(0xFF0F172A), fontSize = 14.sp)
                    Text("\uD83D\uDD25 $streak kun", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${badges.count { it.unlocked }} / ${badges.size} nishon",
                        color = Color(0xFF0F172A),
                        fontSize = 13.sp
                    )
                }
            }
        }

        val titles = listOf("Nishonlar", "Reyting", "Sevimli")
        TabRow(
            selectedTabIndex = tab,
            containerColor = Color(0xFF1E293B),
            contentColor = Color(0xFF00D2FF)
        ) {
            titles.forEachIndexed { i, t ->
                Tab(
                    selected = tab == i,
                    onClick = { tab = i },
                    text = { Text(t, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (tab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(badges) { b ->
                    Card(
                        modifier = Modifier.fillMaxWidth().alpha(if (b.unlocked) 1f else 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (b.unlocked) {
                                            Brush.linearGradient(listOf(Color(0xFFFACC15), Color(0xFFF97316)))
                                        } else {
                                            Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (b.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(b.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(b.description, color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            1 -> Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Eng yaxshi o'quvchilar", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { reload++ }) {
                        Icon(Icons.Default.Refresh, null, tint = Color(0xFF00D2FF))
                    }
                }
                val list = board
                when {
                    boardLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF00D2FF))
                    }

                    list == null -> Box(
                        Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Reytingni yuklab bo'lmadi. Internetni tekshiring.",
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                            if (Backend.lastError.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    Backend.lastError,
                                    color = Color(0xFF64748B),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    list.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Hozircha reyting bo'sh", color = Color(0xFF94A3B8))
                    }

                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(list) { index, row ->
                            val me = row.first == user.name
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (me) Color(0xFF0F3460) else Color(0xFF1E293B)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${index + 1}",
                                        color = if (index < 3) Color(0xFFFACC15) else Color(0xFF94A3B8),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.width(36.dp)
                                    )
                                    Text(
                                        row.first,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = if (me) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("${row.second} ball", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val favLessons = lessons.filter { it.id in favIds }
                if (favLessons.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Sevimli darslar yo'q. Dars ro'yxatida yurakcha belgisini bosib qo'shing.",
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favLessons) { lesson ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onLessonClick(lesson.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        lesson.title,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = {
                                        scope.launch { FavStore.toggle(context, user.name, lesson.id) }
                                    }) {
                                        Icon(Icons.Default.Favorite, null, tint = Color(0xFFF472B6))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}