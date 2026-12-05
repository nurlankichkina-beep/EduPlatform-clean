package com.example.eduplatform.pages

import android.R.attr.progress
import androidx.compose.foundation.background
import com.example.eduplatform.data.isPassed
import com.example.eduplatform.data.Voice
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Backend
import com.example.eduplatform.data.AppSettings
import com.example.eduplatform.data.User
import com.example.eduplatform.data.UserPreferences
import com.example.eduplatform.data.sha256
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    db: AppDatabase,
    user: User,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    val doneLessons by db.courseDao().getDone(user.name).collectAsState(initial = emptyList())
    val tests by db.courseDao().getTests(user.name).collectAsState(initial = emptyList())
    val progress = tests
    val passed = doneLessons.size
    val average = if (tests.isEmpty()) 0 else tests.sumOf { it.score * 100 / it.total.coerceAtLeast(1) } / tests.size
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var messageOk by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(20.dp, CircleShape, spotColor = Color(0xFF00D2FF))
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))),
                contentAlignment = Alignment.Center
            ) {
                Text(user.name.take(1).uppercase(), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
            Text(user.name, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Foydalanuvchi", color = Color(0xFF94A3B8), fontSize = 15.sp)

            Spacer(Modifier.height(24.dp))

            SectionCard("Sozlamalar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tungi rejim", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = AppSettings.dark,
                        onCheckedChange = { enabled ->
                            AppSettings.dark = enabled
                            scope.launch { userPrefs.saveSettings(enabled, AppSettings.lang) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF0F172A),
                            checkedTrackColor = Color(0xFF00D2FF)
                        )
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("AI yordamchi ovozi", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = AppSettings.buddyVoice,
                        onCheckedChange = { enabled ->
                            AppSettings.buddyVoice = enabled
                            if (!enabled) Voice.stopSpeaking()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF0F172A),
                            checkedTrackColor = Color(0xFF00D2FF)
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SectionCard("Sozlamalar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tungi rejim", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = AppSettings.dark,
                        onCheckedChange = { enabled ->
                            AppSettings.dark = enabled
                            scope.launch { userPrefs.saveSettings(enabled, AppSettings.lang) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF0F172A),
                            checkedTrackColor = Color(0xFF00D2FF)
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SectionCard("Parolni almashtirish") {
                PasswordField(oldPassword, "Eski parol") { oldPassword = it }
                Spacer(Modifier.height(8.dp))
                PasswordField(newPassword, "Yangi parol") { newPassword = it }
                Spacer(Modifier.height(8.dp))
                PasswordField(confirmPassword, "Yangi parolni takrorlang") { confirmPassword = it }

                if (message.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        message,
                        color = if (messageOk) Color(0xFF22C55E) else Color(0xFFEF4444),
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        scope.launch {
                            when {
                                oldPassword.isBlank() || newPassword.isBlank() -> {
                                    messageOk = false
                                    message = "Hamma maydonni to'ldiring"
                                }

                                newPassword.length < 4 -> {
                                    messageOk = false
                                    message = "Yangi parol kamida 4 ta belgidan iborat bo'lsin"
                                }

                                newPassword != confirmPassword -> {
                                    messageOk = false
                                    message = "Parollar mos kelmadi"
                                }

                                else -> {
                                    val res = Backend.changePassword(context, user.name, oldPassword, newPassword)
                                    if (res.ok) {
                                        messageOk = true
                                        message = "Parol o'zgartirildi"
                                        oldPassword = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                    } else {
                                        messageOk = false
                                        message = res.message
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00D2FF),
                        contentColor = Color(0xFF0F172A)
                    )
                ) {
                    Text("Saqlash", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    scope.launch {
                        userPrefs.clear()
                        Backend.signOut(context)
                        onLogout()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444), contentColor = Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
                Spacer(Modifier.width(8.dp))
                Text("Tizimdan chiqish", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun PasswordField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(label, color = Color(0xFF475569)) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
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
}