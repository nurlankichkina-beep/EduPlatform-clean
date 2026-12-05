package com.example.eduplatform.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Ilova ochilganda ~2 soniyalik logo animatsiyasi. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.2f) }
    val rotation = remember { Animatable(-30f) }
    val fadeIn = remember { Animatable(0f) }
    val textFade = remember { Animatable(0f) }
    val fadeOut = remember { Animatable(1f) }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val glow by pulse.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        launch { fadeIn.animateTo(1f, tween(500)) }
        launch { rotation.animateTo(0f, tween(900, easing = FastOutSlowInEasing)) }
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(700)
            textFade.animateTo(1f, tween(600))
        }
        delay(1700)
        fadeOut.animateTo(0f, tween(300))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF0F3460))))
            .graphicsLayer { alpha = fadeOut.value },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer {
                            scaleX = glow
                            scaleY = glow
                            alpha = 0.18f * fadeIn.value
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF00D2FF))
                )
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            rotationZ = rotation.value
                            alpha = fadeIn.value
                        }
                        .shadow(24.dp, CircleShape, spotColor = Color(0xFF00D2FF))
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF007BFF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("EP", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(32.dp))
            Text(
                "EduPlatform",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { alpha = textFade.value }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Bilim olishning yangi usuli",
                color = Color(0xFF94A3B8),
                fontSize = 15.sp,
                modifier = Modifier.graphicsLayer { alpha = textFade.value }
            )
        }
    }
}