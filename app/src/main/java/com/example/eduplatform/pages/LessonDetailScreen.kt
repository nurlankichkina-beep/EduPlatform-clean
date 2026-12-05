package com.example.eduplatform.pages

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.eduplatform.data.AiHelper
import com.example.eduplatform.data.Voice
import kotlinx.coroutines.launch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LessonDetailScreen(
    lessonTitle: String,
    lessonContent: String,
    courseTitle: String,
    isLast: Boolean,
    alreadyDone: Boolean,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val reachedEnd by remember {
        derivedStateOf {
            scrollState.maxValue != Int.MAX_VALUE && scrollState.value >= scrollState.maxValue - 40
        }
    }
    val canFinish = alreadyDone || reachedEnd
    var showAsk by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { Voice.stopSpeaking() }
    }

    if (showAsk) {
        AskAiDialog(lessonTitle, lessonContent) { showAsk = false }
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
                Text(lessonTitle, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF))))
                )
                Spacer(Modifier.height(24.dp))

                Text("Dars mazmuni", color = Color(0xFF00D2FF), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = lessonContent,
                    color = Color(0xFFCBD5E1),
                    fontSize = 16.sp,
                    lineHeight = 26.sp
                )

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        try {
                            val query = Uri.encode("$courseTitle $lessonTitle")
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.youtube.com/results?search_query=$query")
                            )
                            context.startActivity(intent)
                        } catch (e: Exception) {
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFF007BFF)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF00D2FF))
                    Spacer(Modifier.width(8.dp))
                    Text("Videoni ko'rish (YouTube)", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { if (Voice.isSpeaking) Voice.stopSpeaking() else Voice.speak(lessonContent) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) {
                    Icon(
                        if (Voice.isSpeaking) Icons.Default.Close else Icons.Default.PlayArrow,
                        null,
                        tint = Color(0xFF22C55E)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (Voice.isSpeaking) "To'xtatish" else "Darsni tinglash",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { showAsk = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFACC15))
                    Spacer(Modifier.width(8.dp))
                    Text("AI dan savol so'rash", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(16.dp))
            }

            Column(modifier = Modifier.padding(24.dp)) {
                if (!canFinish) {
                    Text(
                        "Davom etish uchun darsni oxirigacha o'qing",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                Button(
                    onClick = onFinish,
                    enabled = canFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00D2FF),
                        contentColor = Color(0xFF0F172A),
                        disabledContainerColor = Color(0xFF334155),
                        disabledContentColor = Color(0xFF94A3B8)
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isLast) "Darsni tugatdim" else "Keyingi darsni boshlash",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AskAiDialog(lessonTitle: String, lessonContent: String, onDismiss: () -> Unit) {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        title = { Text("Dars bo'yicha savol", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("Savolingizni yozing", color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0F172A),
                        unfocusedContainerColor = Color(0xFF0F172A),
                        focusedIndicatorColor = Color(0xFF00D2FF),
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF00D2FF)
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(12.dp))
                if (loading) {
                    CircularProgressIndicator(color = Color(0xFF00D2FF), modifier = Modifier.height(24.dp).width(24.dp))
                } else if (answer != null) {
                    Text(answer ?: "", color = Color(0xFFCBD5E1), fontSize = 14.sp, lineHeight = 21.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    loading = true
                    answer = null
                    scope.launch {
                        answer = AiHelper.askAboutLesson(lessonTitle, lessonContent, question)
                        loading = false
                    }
                },
                enabled = question.isNotBlank() && !loading
            ) {
                Text("Yuborish", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Yopish", color = Color(0xFF94A3B8))
            }
        }
    )
}