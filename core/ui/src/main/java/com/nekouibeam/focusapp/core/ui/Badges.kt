package com.nekouibeam.focusapp.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * core:ui 不依賴 core:model，所以身分用 Boolean 表示（呼叫端傳 `state.isParentMode`），
 * 不另外重複定義／依賴 UserRole enum。
 */

/** 角色徽章。規格 §5：常駐顯示目前身分的全圓 chip（家長綠／小孩橘），避免共用裝置搞混。 */
@Composable
fun RoleBadge(isParent: Boolean, modifier: Modifier = Modifier) {
    val containerColor = if (isParent) Color(0xFFDFF3EC) else Color(0xFFFCE3DB)
    val contentColor = if (isParent) Color(0xFF0F6E56) else Color(0xFFB4432A)
    Row(
        modifier = modifier
            .clip(FocusPillShape)
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isParent) "家長" else "小孩",
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

/** 頭像。規格 §5：40dp 圓形、淺色容器底 + 深色單字，家長綠底、小孩橘底。 */
@Composable
fun MemberAvatar(initial: Char, isParent: Boolean, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val containerColor = if (isParent) Color(0xFFDFF3EC) else Color(0xFFFCE3DB)
    val contentColor = if (isParent) Color(0xFF0F6E56) else Color(0xFFB4432A)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.uppercaseChar().toString(),
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * BABY 幣專用膠囊。規格 §2.1：金幣黃只出現在跟 BABY 幣有關的地方，讓「黃色 = 獎勵」成為固定視覺語言，
 * 所以這裡固定用金幣黃容器色，不吃 colorScheme（避免家長端湖水綠把它吃掉）。
 */
@Composable
fun CoinPill(amount: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(FocusPillShape)
            .background(Color(0xFFFFF3E0))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "🪙 $amount",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF8A5A10),
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * 狀態膠囊：icon + 文字同時存在（規格 §8「不以顏色作為唯一資訊管道」），
 * 用於 TaskStatus / WishStatus / FocusResult 等狀態顯示。
 */
@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(FocusPillShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            fontWeight = FontWeight.Medium,
            modifier = if (icon != null) Modifier.padding(start = 4.dp) else Modifier
        )
    }
}
