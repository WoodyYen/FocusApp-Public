package com.nekouibeam.focusapp.core.data.mapper

import com.nekouibeam.focusapp.core.database.entity.ScheduleEntity
import com.nekouibeam.focusapp.core.database.entity.ScheduleRecordEntity
import com.nekouibeam.focusapp.core.model.Schedule
import com.nekouibeam.focusapp.core.model.ScheduleDayOfWeek
import com.nekouibeam.focusapp.core.model.ScheduleRecord
import com.nekouibeam.focusapp.core.model.ScheduleRecordStatus

/**
 * Entity ↔ Domain Model 轉換（DB-001）。
 * repeatDays 的 Set<ScheduleDayOfWeek> ↔ String 轉換在此處理。
 */

// ── Schedule ────────────────────────────────────────────

fun ScheduleEntity.toModel(): Schedule = Schedule(
    id = id,
    childId = childId,
    createdBy = createdBy,
    title = title,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    repeatDays = repeatDaysToSet(repeatDays),
    specificDate = specificDate,
    isEnabled = isEnabled,
    requiresFocus = requiresFocus,
    defaultBonus = defaultBonus,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Schedule.toEntity(): ScheduleEntity = ScheduleEntity(
    id = id,
    childId = childId,
    createdBy = createdBy,
    title = title,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    repeatDays = repeatDaysToString(repeatDays),
    specificDate = specificDate,
    isEnabled = isEnabled,
    requiresFocus = requiresFocus,
    defaultBonus = defaultBonus,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// ── ScheduleRecord ──────────────────────────────────────

fun ScheduleRecordEntity.toModel(): ScheduleRecord = ScheduleRecord(
    id = id,
    scheduleId = scheduleId,
    date = date,
    status = try {
        ScheduleRecordStatus.valueOf(status)
    } catch (_: IllegalArgumentException) {
        ScheduleRecordStatus.PENDING  // 未知值 fallback（DTO-003 精神）
    },
    bonus = bonus,
    isBonusApproved = isBonusApproved,
    isBonusDistributed = isBonusDistributed,
    extraBonus = extraBonus,
    isExtraBonusDistributed = isExtraBonusDistributed,
    createdAt = createdAt
)

fun ScheduleRecord.toEntity(): ScheduleRecordEntity = ScheduleRecordEntity(
    id = id,
    scheduleId = scheduleId,
    date = date,
    status = status.name,
    bonus = bonus,
    isBonusApproved = isBonusApproved,
    isBonusDistributed = isBonusDistributed,
    extraBonus = extraBonus,
    isExtraBonusDistributed = isExtraBonusDistributed,
    createdAt = createdAt
)

// ── 輔助函式 ────────────────────────────────────────────

private fun repeatDaysToSet(value: String): Set<ScheduleDayOfWeek> {
    if (value.isBlank()) return emptySet()
    return value.split(",")
        .mapNotNull { name ->
            try { ScheduleDayOfWeek.valueOf(name.trim()) } catch (_: IllegalArgumentException) { null }
        }
        .toSet()
}

private fun repeatDaysToString(days: Set<ScheduleDayOfWeek>): String =
    days.sortedBy { it.isoValue }.joinToString(",") { it.name }
