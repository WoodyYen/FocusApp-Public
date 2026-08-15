package com.nekouibeam.focusapp.core.data.repository

import com.nekouibeam.focusapp.core.model.Schedule
import com.nekouibeam.focusapp.core.model.ScheduleRecord
import com.nekouibeam.focusapp.core.model.ScheduleRecordStatus
import kotlinx.coroutines.flow.Flow

/**
 * Schedule Repository 介面。
 *
 * Feature 層只透過此介面存取資料（DEP-008），
 * Phase-L 實作只走 Room，Phase-C 切換時僅替換實作（SYNC-000）。
 *
 * - 觀察型 API 回傳 Flow<T>
 * - 單次操作回傳 Result<T>（CONV-003）
 */
interface ScheduleRepository {

    // ── Schedule 模板 ──────────────────────────────────

    /** 取得指定小孩所有行程（含停用的） */
    fun getAllSchedules(childId: String): Flow<List<Schedule>>

    /** 取得指定小孩所有啟用的行程 */
    fun getEnabledSchedules(childId: String): Flow<List<Schedule>>

    /** 單筆查詢 */
    suspend fun getScheduleById(id: String): Schedule?

    /** 新增行程 */
    suspend fun insertSchedule(schedule: Schedule): Result<Unit>

    /** 更新行程 */
    suspend fun updateSchedule(schedule: Schedule): Result<Unit>

    /** 刪除行程 */
    suspend fun deleteSchedule(id: String): Result<Unit>

    // ── ScheduleRecord 紀錄 ────────────────────────────

    /** 取得指定日期範圍內的紀錄（行事曆用） */
    fun getRecordsByDateRange(startMs: Long, endMs: Long): Flow<List<ScheduleRecord>>

    /** 取得某排程的所有紀錄 */
    fun getRecordsByScheduleId(scheduleId: String): Flow<List<ScheduleRecord>>

    /** 新增紀錄 */
    suspend fun insertRecord(record: ScheduleRecord): Result<Unit>

    /** 更新紀錄狀態（例如 PENDING → COMPLETED → VERIFIED） */
    suspend fun updateRecordStatus(recordId: String, status: ScheduleRecordStatus): Result<Unit>

    /** 更新完整紀錄（Bonus 審核、追加等） */
    suspend fun updateRecord(record: ScheduleRecord): Result<Unit>
}
