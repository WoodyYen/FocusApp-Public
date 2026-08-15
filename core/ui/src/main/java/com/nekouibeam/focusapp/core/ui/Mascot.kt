package com.nekouibeam.focusapp.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MascotMood { IDLE, WAITING, CELEBRATING }

/**
 * 品牌吉祥物暫用純向量畫的簡單圓臉 —— 專案目前沒有插畫素材（規格 §6.3 註明之後可換成品牌插畫），
 * 這裡先用 Canvas 畫出一致的臉部語言，讓待機/等待/慶祝三種心情都能重用同一套元件。
 * [breathing] = true 時做規格 §6.3 / §7 的呼吸動畫（scale 1.0↔1.05，2s 循環，FastOutSlowIn）。
 */
@Composable
fun FocusMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    isParent: Boolean = false,
    breathing: Boolean = false,
    mascotSize: Dp = 84.dp
) {
    val containerColor = if (isParent) Color(0xFFDFF3EC) else Color(0xFFFCE3DB)
    val faceColor = if (isParent) Color(0xFF0F6E56) else Color(0xFFB4432A)

    val infiniteTransition = rememberInfiniteTransition(label = "mascotBreathing")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (breathing) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(FocusMotion.BREATHING_PERIOD_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotScale"
    )

    Canvas(
        modifier = modifier
            .size(mascotSize)
            .scale(if (breathing) breathScale else 1f)
    ) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = containerColor, radius = radius, center = center)

        val eyeOffsetX = radius * 0.32f
        val eyeOffsetY = radius * -0.12f
        val eyeSpan = radius * 0.32f

        if (mood == MascotMood.WAITING) {
            listOf(-1f, 1f).forEach { side ->
                drawArc(
                    color = faceColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(
                        center.x + side * eyeOffsetX - eyeSpan / 2f,
                        center.y + eyeOffsetY - eyeSpan / 2f
                    ),
                    size = Size(eyeSpan, eyeSpan),
                    style = Stroke(width = radius * 0.07f)
                )
            }
        } else {
            listOf(-1f, 1f).forEach { side ->
                drawCircle(
                    color = faceColor,
                    radius = radius * 0.09f,
                    center = Offset(center.x + side * eyeOffsetX, center.y + eyeOffsetY)
                )
            }
        }

        val mouthWidth = radius * 0.6f
        val mouthHeight = radius * (if (mood == MascotMood.CELEBRATING) 0.5f else 0.32f)
        val mouthTop = center.y + radius * 0.05f
        drawArc(
            color = faceColor,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - mouthWidth / 2f, mouthTop - mouthHeight / 2f),
            size = Size(mouthWidth, mouthHeight),
            style = Stroke(width = radius * 0.07f)
        )
    }
}
