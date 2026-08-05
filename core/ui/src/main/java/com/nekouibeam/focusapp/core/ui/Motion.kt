package com.nekouibeam.focusapp.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale

/**
 * 動效出處：UI_DESIGN_SPEC.md §7 —— 只用三種動效、200-300ms、FastOutSlowIn。
 * 這裡把規格轉成可重用的 spec，讓所有畫面用同一套節奏，不各自寫 tween。
 */
object FocusMotion {
    val crossfadeSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
    val enterExitDurationMs = 250
    const val BREATHING_PERIOD_MS = 2000

    /** 小孩端元件的按下回饋：Q 彈、有彈性。 */
    val bouncyPress = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)

    /** 家長端元件的按下回饋：一樣有觸感，但穩重不彈跳。 */
    val gentlePress = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
}

/**
 * 按下時輕微縮小取得「可按壓」的實體感，放開後彈回。
 * [bouncy] = true 給小孩端元件用（Q 彈），false 給家長端／破壞性元件用（穩重，避免嬉鬧感）。
 */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    bouncy: Boolean = true,
    pressedScale: Float = 0.96f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = if (bouncy) FocusMotion.bouncyPress else FocusMotion.gentlePress,
        label = "pressScale"
    )
    return this.scale(scale)
}
