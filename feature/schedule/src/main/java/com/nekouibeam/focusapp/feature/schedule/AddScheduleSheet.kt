package com.nekouibeam.focusapp.feature.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nekouibeam.focusapp.core.model.ScheduleDayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleSheet(
    onDismissRequest: () -> Unit,
    onSave: (ScheduleUiEvent.SaveSchedule) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var startHour by remember { mutableIntStateOf(15) }
    var startMinute by remember { mutableIntStateOf(0) }
    var endHour by remember { mutableIntStateOf(16) }
    var endMinute by remember { mutableIntStateOf(0) }
    var selectedDays by remember { mutableStateOf(setOf(
        ScheduleDayOfWeek.MONDAY, ScheduleDayOfWeek.TUESDAY, ScheduleDayOfWeek.WEDNESDAY,
        ScheduleDayOfWeek.THURSDAY, ScheduleDayOfWeek.FRIDAY
    )) }
    var requiresFocus by remember { mutableStateOf(false) }
    var bonusInput by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        windowInsets = WindowInsets.ime
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "新增行程",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // 1. 標題
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("行程名稱") },
                placeholder = { Text("例如：英文課、寫作業") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 2. 時間設定 (簡化版：使用下拉選單或直接輸入，這裡先用簡單按鈕表示，之後可換成 TimePicker)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("開始時間", style = MaterialTheme.typography.labelMedium)
                    TimeInputButton(startHour, startMinute) { h, m -> startHour = h; startMinute = m }
                }
                Text("至", modifier = Modifier.padding(top = 16.dp))
                Column {
                    Text("結束時間", style = MaterialTheme.typography.labelMedium)
                    TimeInputButton(endHour, endMinute) { h, m -> endHour = h; endMinute = m }
                }
            }

            // 3. 重複週期
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("重複", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val days = listOf(
                        "日" to ScheduleDayOfWeek.SUNDAY,
                        "一" to ScheduleDayOfWeek.MONDAY,
                        "二" to ScheduleDayOfWeek.TUESDAY,
                        "三" to ScheduleDayOfWeek.WEDNESDAY,
                        "四" to ScheduleDayOfWeek.THURSDAY,
                        "五" to ScheduleDayOfWeek.FRIDAY,
                        "六" to ScheduleDayOfWeek.SATURDAY
                    )
                    days.forEach { (label, day) ->
                        val isSelected = day in selectedDays
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    selectedDays = if (isSelected) selectedDays - day else selectedDays + day
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // 4. 進階選項
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("專注模式", style = MaterialTheme.typography.bodyLarge)
                    Text("行程開始時引導進入專注計時", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = requiresFocus, onCheckedChange = { requiresFocus = it })
            }

            OutlinedTextField(
                value = bonusInput,
                onValueChange = { bonusInput = it },
                label = { Text("預設獎勵 (BABY 幣)") },
                placeholder = { Text("選填") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // 儲存按鈕
            Button(
                onClick = {
                    val bonus = bonusInput.toIntOrNull()
                    onSave(
                        ScheduleUiEvent.SaveSchedule(
                            title = title.ifBlank { "未命名行程" },
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute,
                            repeatDays = selectedDays,
                            requiresFocus = requiresFocus,
                            defaultBonus = bonus
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && selectedDays.isNotEmpty()
            ) {
                Text("儲存")
            }
        }
    }
}

// 暫時的時間輸入按鈕 (點擊跳出時鐘的佔位邏輯，實務上可串接 TimePickerDialog)
@Composable
private fun TimeInputButton(hour: Int, minute: Int, onTimeChange: (Int, Int) -> Unit) {
    // 為了簡單呈現，點擊時小時自動 +1 作為展示
    OutlinedButton(onClick = { 
        val nextHour = (hour + 1) % 24
        onTimeChange(nextHour, minute)
    }) {
        Text(String.format("%02d:%02d", hour, minute), style = MaterialTheme.typography.titleMedium)
    }
}
