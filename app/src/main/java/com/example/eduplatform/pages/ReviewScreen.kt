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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AiHelper
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Buddy
import com.example.eduplatform.data.TestQuestion
import com.example.eduplatform.data.WrongStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Noto'g'ri javob berilgan savollarni qayta takrorlash. */
@Composable
fun ReviewScreen(
    db: AppDatabase,
    userName: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var queue by remember { mutableStateOf<List<TestQuestion>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var fixed by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf<String?>(null) }
    var explaining by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val ids = WrongStore.flow(context, userName).first()
        queue = ids.mapNotNull { db.courseDao().getQuestionById(it) }.shuffled()
        loading = false
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Text("Xatolar ustida ishlash", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF00D2FF))
                }

                queue.isEmpty() -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Takrorlash uchun xato savollar yo'q. Barakalla!",
                        color = Color(0xFF94A3B8),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }

                index >= queue.size -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Takrorlash tugadi", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "$fixed / ${queue.size} ta savolga to'g'ri javob berdingiz",
                        color = Color(0xFF00D2FF),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00D2FF),
                            contentColor = Color(0xFF0F172A)
                        )
                    ) {
                        Text("Orqaga", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    val q = queue[index]
                    val options = listOf("A" to q.optionA, "B" to q.optionB, "C" to q.optionC)
                    val correctText = options.first { it.first == q.correctOption }.second

                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
                    ) {
                        Text(
                            "Savol ${index + 1} / ${queue.size}",
                            color = Color(0xFF00D2FF),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(q.question, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, lineHeight = 29.sp)
                        Spacer(Modifier.height(20.dp))

                        options.forEach { option ->
                            val container = when {
                                selected == null -> Color(0xFF1E293B)
                                option.first == q.correctOption -> Color(0xFF166534)
                                option.first == selected -> Color(0xFF991B1B)
                                else -> Color(0xFF1E293B)
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable(enabled = selected == null) {
                                        selected = option.first
                                        if (option.first == q.correctOption) {
                                            fixed++
                                            Buddy.praise()
                                            scope.launch { WrongStore.remove(context, userName, q.id) }
                                        } else {
                                            Buddy.encourage()
                                            explanation = null
                                            explaining = true
                                            scope.launch {
                                                explanation = AiHelper.explain(q.question, correctText, option.second)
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
                                        Text(option.first, color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Text(option.second, color = Color.White, fontSize = 16.sp)
                                }
                            }
                        }

                        if (selected != null && selected != q.correctOption) {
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

                        Spacer(Modifier.height(20.dp))

                        if (selected != null) {
                            Button(
                                onClick = {
                                    index++
                                    selected = null
                                    explanation = null
                                    explaining = false
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF00D2FF),
                                    contentColor = Color(0xFF0F172A)
                                )
                            ) {
                                Text(
                                    if (index < queue.size - 1) "Keyingisi" else "Tugatish",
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