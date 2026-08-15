package com.nekouibeam.focusapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity，對應 ARCHITECTURE_SPEC §4.8 Schedule。
 * 表名 `schedules`，以 childId 建立索引加速查詢。
 */
@Entity(
    tableName = "schedules",
    indices = [Index("childId")]
)
data class ScheduleEntity(
    @PrimaryKey val id: String,
    val childId: String,
    val createdBy: String,
    val title: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val repeatDays: String,          // 逗號分隔，如 "MONDAY,WEDNESDAY,FRIDAY"
    val specificDate: Long? = null,
    val isEnabled: Boolean = true,
    val requiresFocus: Boolean = false,
    val defaultBonus: Int? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val isDirty: Int = 0             // SYNC-003 預留
)
