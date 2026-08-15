package com.nekouibeam.focusapp.feature.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nekouibeam.focusapp.core.data.repository.ScheduleRepository
import com.nekouibeam.focusapp.core.model.Schedule
import com.nekouibeam.focusapp.core.model.ScheduleDayOfWeek
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

/**
 * Schedule 行事曆的 ViewModel（@HiltViewModel, UDF-004）。
 *
 * TODO: childId 目前寫死為 "local_child"，待 :feature:auth 完成後從 UserSession 取得。
 */
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: ScheduleRepository
) : ViewModel() {

    // ── 暫時寫死的 childId（Phase-L 單機模式）──────────
    private val childId = "local_child"

    // ── 內部狀態 ─────────────────────────────────────────
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _isAddSheetVisible = MutableStateFlow(false)

    private val _effect = Channel<ScheduleEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    // ── UI State ────────────────────────────────────────
    val uiState = combine(
        _currentMonth,
        _selectedDate,
        _isAddSheetVisible,
        repository.getEnabledSchedules(childId)
    ) { month, selectedDate, isAddSheetVisible, schedules ->
        buildSuccessState(month, selectedDate, isAddSheetVisible, schedules)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScheduleUiState.Loading
    )

    // ── Event 處理 ──────────────────────────────────────

    fun onEvent(event: ScheduleUiEvent) {
        when (event) {
            is ScheduleUiEvent.SelectDate -> {
                _selectedDate.value = event.date
            }
            is ScheduleUiEvent.ChangeMonth -> {
                val newMonth = _currentMonth.value.plusMonths(event.offset.toLong())
                _currentMonth.value = newMonth
                // 切月時選中該月的第一天（或今天，如果在當月）
                val today = LocalDate.now()
                _selectedDate.value = if (newMonth == YearMonth.from(today)) {
                    today
                } else {
                    newMonth.atDay(1)
                }
            }
            is ScheduleUiEvent.SetAddSheetVisible -> {
                _isAddSheetVisible.value = event.visible
            }
            is ScheduleUiEvent.SaveSchedule -> {
                saveNewSchedule(event)
            }
        }
    }

    private fun saveNewSchedule(event: ScheduleUiEvent.SaveSchedule) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newSchedule = Schedule(
                id = java.util.UUID.randomUUID().toString(),
                childId = childId,
                createdBy = "local_parent", // 暫時寫死
                title = event.title,
                startHour = event.startHour,
                startMinute = event.startMinute,
                endHour = event.endHour,
                endMinute = event.endMinute,
                repeatDays = event.repeatDays,
                specificDate = null, // 暫時只支援週期行程
                isEnabled = true,
                requiresFocus = event.requiresFocus,
                defaultBonus = event.defaultBonus,
                createdAt = now,
                updatedAt = now
            )
            repository.insertSchedule(newSchedule)
            _isAddSheetVisible.value = false // 存檔後關閉視窗
        }
    }

    // ── 內部邏輯 ────────────────────────────────────────

    /**
     * 根據當月、選中日期、所有啟用的行程，建構 [ScheduleUiState.Success]。
     */
    private fun buildSuccessState(
        month: YearMonth,
        selectedDate: LocalDate,
        isAddSheetVisible: Boolean,
        schedules: List<Schedule>
    ): ScheduleUiState.Success {
        val today = LocalDate.now()
        val daysInMonth = buildCalendarDays(month, schedules, today)

        // 篩出選中日期的行程
        val selectedDayOfWeek = selectedDate.dayOfWeek.toScheduleDayOfWeek()
        val selectedEpochMs = selectedDate.atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        val schedulesForDate = schedules.filter { schedule ->
            isScheduleOnDate(schedule, selectedDate, selectedDayOfWeek, selectedEpochMs)
        }

        return ScheduleUiState.Success(
            currentMonth = month,
            selectedDate = selectedDate,
            daysInMonth = daysInMonth,
            schedulesForSelectedDate = schedulesForDate.map { ScheduleWithRecord(it, null) },
            isAddSheetVisible = isAddSheetVisible
        )
    }

    /**
     * 建構月曆的格子資料（含前後月份的填充日期）。
     */
    private fun buildCalendarDays(
        month: YearMonth,
        schedules: List<Schedule>,
        today: LocalDate
    ): List<CalendarDay> {
        val firstDayOfMonth = month.atDay(1)
        val lastDayOfMonth = month.atEndOfMonth()

        // 從該月第一天所在的星期日開始
        val startDate = firstDayOfMonth.minusDays(
            ((firstDayOfMonth.dayOfWeek.value % 7)).toLong()
        )

        val days = mutableListOf<CalendarDay>()
        var current = startDate

        // 產生 6 週的格子（42 天）
        repeat(42) {
            val dayOfWeek = current.dayOfWeek.toScheduleDayOfWeek()
            val epochMs = current.atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli()

            val hasSchedule = schedules.any { schedule ->
                isScheduleOnDate(schedule, current, dayOfWeek, epochMs)
            }

            days.add(
                CalendarDay(
                    date = current,
                    isCurrentMonth = YearMonth.from(current) == month,
                    isToday = current == today,
                    hasSchedule = hasSchedule
                )
            )
            current = current.plusDays(1)
        }

        return days
    }

    /**
     * 判斷某個行程是否落在指定日期上。
     */
    private fun isScheduleOnDate(
        schedule: Schedule,
        date: LocalDate,
        dayOfWeek: ScheduleDayOfWeek,
        dateEpochMs: Long
    ): Boolean {
        // 週期行程：檢查星期是否匹配
        if (schedule.repeatDays.isNotEmpty()) {
            return dayOfWeek in schedule.repeatDays
        }
        // 單次行程：檢查日期是否匹配
        val specificDate = schedule.specificDate
        if (specificDate != null) {
            val scheduleDate = java.time.Instant.ofEpochMilli(specificDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            return date == scheduleDate
        }
        return false
    }
}

// ── 擴展函式 ────────────────────────────────────────────

/**
 * java.time.DayOfWeek → 自定義 ScheduleDayOfWeek。
 */
private fun DayOfWeek.toScheduleDayOfWeek(): ScheduleDayOfWeek = when (this) {
    DayOfWeek.MONDAY -> ScheduleDayOfWeek.MONDAY
    DayOfWeek.TUESDAY -> ScheduleDayOfWeek.TUESDAY
    DayOfWeek.WEDNESDAY -> ScheduleDayOfWeek.WEDNESDAY
    DayOfWeek.THURSDAY -> ScheduleDayOfWeek.THURSDAY
    DayOfWeek.FRIDAY -> ScheduleDayOfWeek.FRIDAY
    DayOfWeek.SATURDAY -> ScheduleDayOfWeek.SATURDAY
    DayOfWeek.SUNDAY -> ScheduleDayOfWeek.SUNDAY
}
