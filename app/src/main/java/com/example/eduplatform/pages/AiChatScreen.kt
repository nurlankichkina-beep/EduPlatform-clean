package com.example.eduplatform.pages

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.eduplatform.data.AiService
import com.example.eduplatform.data.Voice
import kotlinx.coroutines.launch

@Composable
fun AiChatScreen() {
    val context = LocalContext.current
    var question by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<Pair<String, Boolean>>()) }
    var isLoading by remember { mutableStateOf(false) }
    var speakAnswers by remember { mutableStateOf(true) }
    var conversationMode by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val aiService = remember { AiService() }
    val listState = rememberLazyListState()

    DisposableEffect(Unit) {
        Voice.chatActive = true
        onDispose {
            Voice.chatActive = false
            Voice.stopListening()
            Voice.stopSpeaking()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "chat")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "gradient"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "pulse"
    )

    var sendRef: (String) -> Unit = {}

    fun startListen() {
        hint = ""
        Voice.startListening(
            onResult = { heard -> sendRef(heard) },
            onFailed = {
                conversationMode = false
                hint = "Ovoz eshitilmadi. Mikrofon tugmasini bosib, qayta urinib ko'ring."
            }
        )
    }

    fun send(text: String) {
        if (text.isBlank() || isLoading) return
        hint = ""
        messages = messages + (text to true)
        question = ""
        isLoading = true
        scope.launch {
            val answer = aiService.askAi(text)
            messages = messages + (answer to false)
            isLoading = false
            if (speakAnswers || conversationMode) {
                Voice.speak(answer) {
                    if (conversationMode) startListen()
                }
            }
        }
    }

    sendRef = ::send

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListen()
        } else {
            conversationMode = false
            hint = "Mikrofondan foydalanish uchun ruxsat bering"
        }
    }

    fun requestListen() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) startListen() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val status = when {
        Voice.isListening -> "Tinglayapman... gapiring"
        Voice.isSpeaking -> "AI gapiryapti..."
        else -> hint
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F3460)),
                    start = Offset(gradientOffset, 0f),
                    end = Offset(gradientOffset + 1000f, 1000f)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(10.dp, CircleShape, spotColor = Color(0xFF00D2FF))
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("AI Yordamchi", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Yozing yoki gapiring", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    speakAnswers = !speakAnswers
                    if (!speakAnswers) Voice.stopSpeaking()
                }) {
                    Icon(
                        imageVector = if (speakAnswers) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Ovoz",
                        tint = if (speakAnswers) Color(0xFF00D2FF) else Color(0xFF64748B)
                    )
                }
                TextButton(onClick = {
                    messages = emptyList()
                    aiService.clearHistory()
                    conversationMode = false
                    Voice.stopListening()
                    Voice.stopSpeaking()
                }) {
                    Text("Tozalash", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Suhbat rejimi (qo'llarsiz)", color = Color(0xFFCBD5E1), fontSize = 14.sp)
                Switch(
                    checked = conversationMode,
                    onCheckedChange = { enabled ->
                        conversationMode = enabled
                        if (enabled) {
                            requestListen()
                        } else {
                            Voice.stopListening()
                            Voice.stopSpeaking()
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0F172A),
                        checkedTrackColor = Color(0xFF00D2FF)
                    )
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    null,
                                    tint = Color(0xFF00D2FF),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    "Men AI yordamchiman.\nSavolni yozing yoki mikrofonni bosib gapiring.",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                items(messages) { (text, isUser) ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = if (isUser) 20.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 20.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) Color(0xFF00D2FF) else Color(0xFF1E293B)
                            ),
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .shadow(8.dp, RoundedCornerShape(20.dp))
                        ) {
                            Text(
                                text = text.replace("**", ""),
                                modifier = Modifier.padding(16.dp),
                                color = if (isUser) Color(0xFF0F172A) else Color.White,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
                if (isLoading) {
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF00D2FF),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text("O'ylayapti...", color = Color(0xFF94A3B8), fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (status.isNotEmpty()) {
                Text(
                    status,
                    color = if (Voice.isListening) Color(0xFFEF4444) else Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("Savol yozing...", color = Color(0xFF64748B)) },
                    modifier = Modifier.weight(1f).shadow(10.dp, RoundedCornerShape(24.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedIndicatorColor = Color(0xFF00D2FF),
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (Voice.isListening) {
                            Voice.stopListening()
                            conversationMode = false
                        } else {
                            requestListen()
                        }
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            val s = if (Voice.isListening) pulse else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .background(
                            color = if (Voice.isListening) Color(0xFFEF4444) else Color(0xFF334155),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (Voice.isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Mikrofon",
                        tint = if (Voice.isListening) Color.White else Color(0xFF00D2FF)
                    )
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { send(question) },
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = if (question.isNotBlank() && !isLoading) Color(0xFF00D2FF) else Color(0xFF334155),
                            shape = CircleShape
                        ),
                    enabled = question.isNotBlank() && !isLoading
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        "Yuborish",
                        tint = if (question.isNotBlank() && !isLoading) Color(0xFF0F172A) else Color(0xFF64748B)
                    )
                }
            }
        }
    }
}