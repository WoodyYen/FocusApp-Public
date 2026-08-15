package com.nekouibeam.focusapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room Entity，對應 ARCHITECTURE_SPEC §4.9 ScheduleRecord。
 * 表名 `schedule_records`，以 scheduleId 建立索引。
 */
@Entity(
    tableName = "schedule_records",
    indices = [Index("scheduleId")]
)
data class ScheduleRecordEntity(
    @PrimaryKey val id: String,
    val scheduleId: String,
    val date: Long,
    val status: String,                     // ScheduleRecordStatus.name
    val bonus: Int? = null,
    val isBonusApproved: Boolean = false,
    val isBonusDistributed: Boolean = false,
    val extraBonus: Int? = null,
    val isExtraBonusDistributed: Boolean = false,
    val createdAt: Long,
    val isDirty: Int = 0                    // SYNC-003 預留
)
