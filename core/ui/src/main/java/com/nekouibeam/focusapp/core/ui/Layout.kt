package com.nekouibeam.focusapp.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** 統一 Schedule / Rewards / Group 三個畫面各自重複的「分隔線 + 小標題」樣式。 */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** 清單／區塊沒有內容時的共用畫面：吉祥物 + 標題 + 可選說明，取代各畫面各自寫的純文字空狀態。 */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isParent: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FocusMascot(mood = MascotMood.IDLE, isParent = isParent, mascotSize = 64.dp)
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * 破壞性動作的確認彈窗（規格 §5：解除綁定／刪除這類動作必跳確認 Dialog，Dialog 內確認鈕才是紅色實心）。
 * 各畫面只需提供文案，不必各自組 AlertDialog + 紅色按鈕。
 */
@Composable
fun FocusConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "取消"
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = FocusShapes.medium,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            FocusPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                bouncy = false,
                height = 44.dp,
                solidColor = MaterialTheme.colorScheme.error
            )
        },
        dismissButton = {
            FocusSecondaryButton(text = dismissLabel, onClick = onDismiss, height = 44.dp)
        }
    )
}
