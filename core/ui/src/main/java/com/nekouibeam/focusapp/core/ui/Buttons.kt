package com.nekouibeam.focusapp.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 主按鈕。規格出處：UI_DESIGN_SPEC.md §5——實心 primary 底、每畫面最多一顆、
 * 進行中把文字換成「…中」並 disable。這裡額外加上漸層底 + 柔和陰影 + 按壓回彈，撐出「質感」。
 * [bouncy] 預設給小孩端用（Q 彈）；家長端畫面呼叫時傳 false 維持穩重。
 */
@Composable
fun FocusPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    bouncy: Boolean = true,
    height: Dp = 52.dp,
    /** 破壞性確認鈕（規格 §5：Dialog 內確認鈕才是紅色實心）等特例可覆蓋成單一實色，不吃漸層。 */
    solidColor: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val extras = FocusExtras.colors
    val fillBrush = when {
        !enabled -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
        )
        solidColor != null -> Brush.verticalGradient(listOf(solidColor, solidColor))
        else -> Brush.verticalGradient(listOf(extras.gradientTop, extras.gradientBottom))
    }
    val shadowTint = solidColor ?: extras.shadowTint

    Box(
        modifier = modifier
            .pressScale(interactionSource, bouncy = bouncy)
            .height(height)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = FocusPillShape,
                ambientColor = shadowTint.copy(alpha = 0.25f),
                spotColor = shadowTint.copy(alpha = 0.35f)
            )
            .clip(FocusPillShape)
            .background(fillBrush)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isLoading,
                onClick = onClick
            )
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

/** 次按鈕。規格 §5：1.5dp 砂色邊框 + 暖灰文字，用於「取消」「拒絕」這類非主要動作。 */
@Composable
fun FocusSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interactionSource, bouncy = false, pressedScale = 0.97f)
            .height(height)
            .clip(FocusPillShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.5.dp, MaterialTheme.colorScheme.outline, FocusPillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 破壞性動作的文字按鈕（規格 §5）。本身只負責樣式，呼叫端仍須跳出 [FocusConfirmDialog] 才能真的執行，
 * 防止小孩誤觸一鍵刪除／解綁。
 */
@Composable
fun FocusTextDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}
