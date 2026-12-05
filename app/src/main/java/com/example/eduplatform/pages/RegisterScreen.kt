package com.example.eduplatform.pages

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.AppDatabase
import com.example.eduplatform.data.Backend
import com.example.eduplatform.data.User
import com.example.eduplatform.data.UserPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    db: AppDatabase,
    onRegisterSuccess: (User) -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }

    val infiniteTransition = rememberInfiniteTransition()
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF0F3460)
                    ),
                    start = Offset(gradientOffset, 0f),
                    end = Offset(gradientOffset + 1500f, 2000f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-100).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(Color(0xFF00D2FF).copy(alpha = 0.05f))
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = 250.dp, y = 600.dp)
                .clip(CircleShape)
                .background(Color(0xFF00D2FF).copy(alpha = 0.05f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(20.dp, CircleShape, spotColor = Color(0xFF00D2FF))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00D2FF), Color(0xFF007BFF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("EP", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
            }

            Spacer(Modifier.height(24.dp))
            Text("Ro'yxatdan o'tish", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(32.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Ismingiz", color = Color(0xFF94A3B8), fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Ismingizni kiriting", color = Color(0xFF475569)) },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = Color(0xFF00D2FF)) },
                    modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B), unfocusedContainerColor = Color(0xFF1E293B),
                        focusedIndicatorColor = Color(0xFF00D2FF), unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF00D2FF)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Parol", color = Color(0xFF94A3B8), fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Parolingizni kiriting", color = Color(0xFF475569)) },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF00D2FF)) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = Color(0xFF00D2FF))
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B), unfocusedContainerColor = Color(0xFF1E293B),
                        focusedIndicatorColor = Color(0xFF00D2FF), unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF00D2FF)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(errorMessage, color = Color(0xFFEF4444), fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isBlank() || password.isBlank()) errorMessage = "Iltimos, barcha maydonlarni to'ldiring"
                    else if (name.trim().length < 2) errorMessage = "Ism kamida 2 ta belgidan iborat bo'lsin"
                    else if (password.length < 4) errorMessage = "Parol kamida 4 ta belgidan iborat bo'lsin"
                    else {
                        isLoading = true
                        errorMessage = ""
                        scope.launch {
                            val result = Backend.register(context, name, password)
                            if (result.ok) {
                                onRegisterSuccess(User(name = result.name, email = "", password = ""))
                            } else {
                                errorMessage = result.message
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).shadow(15.dp, RoundedCornerShape(16.dp), spotColor = Color(0xFF00D2FF)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00D2FF), contentColor = Color(0xFF0F172A)),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color(0xFF0F172A), modifier = Modifier.size(24.dp))
                else Text("Ro'yxatdan o'tish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Text("Akkountingiz bormi? ", color = Color(0xFF94A3B8), fontSize = 16.sp)
                Text("Kirish", color = Color(0xFF00D2FF), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onNavigateBack() })
            }
        }
    }
}