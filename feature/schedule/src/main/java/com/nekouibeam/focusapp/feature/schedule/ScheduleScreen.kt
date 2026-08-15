package com.nekouibeam.focusapp.feature.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// ── Route（stateful，注入 ViewModel）UDF-003 ────────────

/**
 * Stateful Route：注入 ViewModel，收集 UiState，轉發 UiEvent。
 * NavHost 掛載此函式。
 */
@Composable
fun ScheduleRoute(
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScheduleScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}

// ── Screen（stateless，可 Preview）UDF-003 ──────────────

/**
 * Stateless Screen：接收 state 和 event callback，負責純 UI 渲染。
 */
@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState = ScheduleUiState.Loading,
    onEvent: (ScheduleUiEvent) -> Unit = {}
) {
    when (uiState) {
        is ScheduleUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is ScheduleUiState.Success -> {
            ScheduleContent(
                state = uiState,
                onEvent = onEvent
            )
        }
    }
}

// ── 主內容 ──────────────────────────────────────────────

@Composable
private fun ScheduleContent(
    state: ScheduleUiState.Success,
    onEvent: (ScheduleUiEvent) -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(ScheduleUiEvent.SetAddSheetVisible(true)) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // 月份切換標題
            MonthHeader(
                currentMonth = state.currentMonth,
                onPreviousMonth = { onEvent(ScheduleUiEvent.ChangeMonth(-1)) },
                onNextMonth = { onEvent(ScheduleUiEvent.ChangeMonth(1)) }
            )

            // 星期標頭
            WeekdayHeader()

            // 月曆格子
            CalendarGrid(
                days = state.daysInMonth,
                selectedDate = state.selectedDate,
                onDateSelected = { onEvent(ScheduleUiEvent.SelectDate(it)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 分隔線
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 選中日期的行程列表
            ScheduleList(
                selectedDate = state.selectedDate,
                schedules = state.schedulesForSelectedDate
            )
        }

        // 彈出新增視窗
        if (state.isAddSheetVisible) {
            AddScheduleSheet(
                onDismissRequest = { onEvent(ScheduleUiEvent.SetAddSheetVisible(false)) },
                onSave = { onEvent(it) }
            )
        }
    }
}

// ── 月份切換標題 ────────────────────────────────────────

@Composable
private fun MonthHeader(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPreviousMonth) {
            Text("◀", fontSize = 18.sp)
        }

        Text(
            text = "${currentMonth.year} 年 ${currentMonth.monthValue} 月",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        TextButton(onClick = onNextMonth) {
            Text("▶", fontSize = 18.sp)
        }
    }
}

// ── 星期標頭 ────────────────────────────────────────────

@Composable
private fun WeekdayHeader() {
    val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        weekdays.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ── 月曆格子 ────────────────────────────────────────────

@Composable
private fun CalendarGrid(
    days: List<CalendarDay>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    // 6 行 x 7 列
    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
        for (week in 0 until 6) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (dayIndex in 0 until 7) {
                    val index = week * 7 + dayIndex
                    if (index < days.size) {
                        val day = days[index]
                        CalendarDayCell(
                            day = day,
                            isSelected = day.date == selectedDate,
                            onClick = { onDateSelected(day.date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// ── 日期格子 ────────────────────────────────────────────

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !day.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        day.isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        day.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Normal
        )

        // 行程小圓點指示
        if (day.hasSchedule) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.primary
                    )
            )
        }
    }
}

// ── 選中日期的行程列表 ──────────────────────────────────

@Composable
private fun ScheduleList(
    selectedDate: LocalDate,
    schedules: List<ScheduleWithRecord>
) {
    val dateLabel = "${selectedDate.monthValue}/${selectedDate.dayOfMonth} (${
        selectedDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.TAIWAN)
    })"

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "📅 $dateLabel 的行程",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        if (schedules.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "這天沒有行程 🎉",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(schedules) { item ->
                    ScheduleCard(item)
                }
            }
        }
    }
}

// ── 行程卡片 ────────────────────────────────────────────

@Composable
private fun ScheduleCard(item: ScheduleWithRecord) {
    val schedule = item.schedule
    val timeText = String.format(
        "%02d:%02d - %02d:%02d",
        schedule.startHour, schedule.startMinute,
        schedule.endHour, schedule.endMinute
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 時間色條
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (schedule.requiresFocus) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schedule.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 狀態標記
            if (schedule.requiresFocus) {
                Text(
                    text = "🎯",
                    fontSize = 20.sp
                )
            }

            val bonus = schedule.defaultBonus
            if (bonus != null && bonus > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🪙$bonus",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}
