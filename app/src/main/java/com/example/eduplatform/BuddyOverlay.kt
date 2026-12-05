package com.example.eduplatform

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.Buddy
import com.example.eduplatform.data.Voice
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun BoxScope.BuddyOverlay(visible: Boolean) {
    LaunchedEffect(Buddy.tick) {
        if (Buddy.message != null) {
            delay(5000)
            Buddy.message = null
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            while (true) {
                delay((60_000L..120_000L).random())
                if (!Voice.isSpeaking && !Voice.isListening && !Voice.chatActive) {
                    Buddy.idle()
                }
            }
        }
    }

    if (!visible) return

    var offsetY by remember { mutableFloatStateOf(140f) }
    val scale = remember { Animatable(1f) }
    val wiggle = remember { Animatable(0f) }

    LaunchedEffect(Buddy.tick) {
        scale.animateTo(
            1.35f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }

    LaunchedEffect(Buddy.tick) {
        repeat(3) {
            wiggle.animateTo(12f, tween(90))
            wiggle.animateTo(-12f, tween(90))
        }
        wiggle.animateTo(0f, tween(90))
    }

    val infinite = rememberInfiniteTransition(label = "buddy")
    val bob by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )

    Row(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .offset { IntOffset(14.dp.roundToPx(), offsetY.roundToInt()) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        val msg = Buddy.message
        if (msg != null) {
            Card(
                modifier = Modifier.widthIn(max = 220.dp).padding(end = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Text(msg, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
            }
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    translationY = bob
                    rotationZ = wiggle.value
                }
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Buddy.emotion.c1, Buddy.emotion.c2)))
                .border(if (Voice.isSpeaking) 3.dp else 0.dp, Color.White, CircleShape)
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        offsetY = (offsetY + delta).coerceIn(-700f, 700f)
                    }
                )
                .clickable { Buddy.tap() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Buddy.emotion.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}