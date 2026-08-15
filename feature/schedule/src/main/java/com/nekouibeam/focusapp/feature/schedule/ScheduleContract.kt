package com.nekouibeam.focusapp.feature.schedule

import com.nekouibeam.focusapp.core.model.Schedule
import com.nekouibeam.focusapp.core.model.ScheduleRecord
import java.time.LocalDate
import java.time.YearMonth

/**
 * Schedule UI 契約（UDF-001）。
 */

// ── UiState ─────────────────────────────────────────────

sealed interface ScheduleUiState {
    data object Loading : ScheduleUiState

    data class Success(
        /** 當前顯示的月份 */
        val currentMonth: YearMonth,
        /** 選中的日期 */
        val selectedDate: LocalDate,
        /** 月曆格子資料 */
        val daysInMonth: List<CalendarDay>,
        /** 選中日期的行程列表（模板 + 對應的紀錄） */
        val schedulesForSelectedDate: List<ScheduleWithRecord>,
        /** 是否顯示新增行程的 BottomSheet */
        val isAddSheetVisible: Boolean = false
    ) : ScheduleUiState
}

/**
 * 月曆上的每一天。
 */
data class CalendarDay(
    val date: LocalDate,
    /** 是否屬於當前顯示的月份（前後填充的灰色日期 = false） */
    val isCurrentMonth: Boolean,
    /** 是否為今天 */
    val isToday: Boolean,
    /** 該天是否有行程（顯示小圓點） */
    val hasSchedule: Boolean
)

/**
 * 行程模板 + 當天紀錄的組合，供 UI 顯示用。
 */
data class ScheduleWithRecord(
    val schedule: Schedule,
    val record: ScheduleRecord?
)

// ── UiEvent ─────────────────────────────────────────────

sealed interface ScheduleUiEvent {
    /** 選擇某個日期 */
    data class SelectDate(val date: LocalDate) : ScheduleUiEvent
    /** 切換月份（offset = +1 或 -1） */
    data class ChangeMonth(val offset: Int) : ScheduleUiEvent
    /** 顯示或隱藏新增行程視窗 */
    data class SetAddSheetVisible(val visible: Boolean) : ScheduleUiEvent
    /** 儲存新行程 */
    data class SaveSchedule(
        val title: String,
        val startHour: Int,
        val startMinute: Int,
        val endHour: Int,
        val endMinute: Int,
        val repeatDays: Set<com.nekouibeam.focusapp.core.model.ScheduleDayOfWeek>,
        val requiresFocus: Boolean,
        val defaultBonus: Int?
    ) : ScheduleUiEvent
}

// ── Effect（一次性事件，走 Channel，UDF-002）─────────────

sealed interface ScheduleEffect {
    data class ShowError(val message: String) : ScheduleEffect
}
