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

import java.util.Locale

/**
 * ?啣?銵???BottomSheet
 */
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
    var selectedDays by remember {
        mutableStateOf(
            setOf(
                ScheduleDayOfWeek.MONDAY, ScheduleDayOfWeek.TUESDAY, ScheduleDayOfWeek.WEDNESDAY,
                ScheduleDayOfWeek.THURSDAY, ScheduleDayOfWeek.FRIDAY
            )
        )
    }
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
                text = "?啣?銵?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("銵??迂") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("????", style = MaterialTheme.typography.bodySmall)
                    TimeInputButton(startHour, startMinute) { h, m ->
                        startHour = h
                        startMinute = m
                    }
                }
                Text("嚚?, modifier = Modifier.padding(top = 16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("蝯???", style = MaterialTheme.typography.bodySmall)
                    TimeInputButton(endHour, endMinute) { h, m ->
                        endHour = h
                        endMinute = m
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("???望?", style = MaterialTheme.typography.titleSmall)
                DayOfWeekSelector(selectedDays = selectedDays) { day ->
                    selectedDays = if (selectedDays.contains(day)) {
                        selectedDays - day
                    } else {
                        selectedDays + day
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("?閬?瘜冽芋撘?, style = MaterialTheme.typography.bodyLarge)
                Switch(checked = requiresFocus, onCheckedChange = { requiresFocus = it })
            }

            OutlinedTextField(
                value = bonusInput,
                onValueChange = { if (it.all { char -> char.isDigit() }) bonusInput = it },
                label = { Text("?身憿?? (?舫)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            val isTimeValid = (startHour * 60 + startMinute) < (endHour * 60 + endMinute)
            
            if (!isTimeValid) {
                Text(
                    text = "開始時間必須早於結束時間",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Button(
                onClick = {
                    onSave(
                        ScheduleUiEvent.SaveSchedule(
                            title = title,
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute,
                            repeatDays = selectedDays,
                            requiresFocus = requiresFocus,
                            defaultBonus = bonusInput.toIntOrNull()
                        )
                    )
                    onDismissRequest()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && selectedDays.isNotEmpty() && isTimeValid
            ) {
                Text("?脣?銵?")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeInputButton(hour: Int, minute: Int, onTimeChange: (Int, Int) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = true
    )

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            String.format(Locale.getDefault(), "%02d:%02d", hour, minute),
            style = MaterialTheme.typography.titleMedium
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("??")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(timePickerState.hour, timePickerState.minute)
                    showDialog = false
                }) {
                    Text("蝣箏?")
                }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}

@Composable
private fun DayOfWeekSelector(
    selectedDays: Set<ScheduleDayOfWeek>,
    onDayToggle: (ScheduleDayOfWeek) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val days = ScheduleDayOfWeek.entries
        days.forEach { day ->
            val isSelected = selectedDays.contains(day)
            val dayName = when (day) {
                ScheduleDayOfWeek.MONDAY -> "銝"
                ScheduleDayOfWeek.TUESDAY -> "鈭?
                ScheduleDayOfWeek.WEDNESDAY -> "銝?
                ScheduleDayOfWeek.THURSDAY -> "??
                ScheduleDayOfWeek.FRIDAY -> "鈭?
                ScheduleDayOfWeek.SATURDAY -> "??
                ScheduleDayOfWeek.SUNDAY -> "??
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onDayToggle(day) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayName,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
