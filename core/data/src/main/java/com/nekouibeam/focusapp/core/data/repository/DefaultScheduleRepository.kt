package com.nekouibeam.focusapp.core.data.repository

import com.nekouibeam.focusapp.core.data.mapper.toEntity
import com.nekouibeam.focusapp.core.data.mapper.toModel
import com.nekouibeam.focusapp.core.database.dao.ScheduleDao
import com.nekouibeam.focusapp.core.database.dao.ScheduleRecordDao
import com.nekouibeam.focusapp.core.model.Schedule
import com.nekouibeam.focusapp.core.model.ScheduleRecord
import com.nekouibeam.focusapp.core.model.ScheduleRecordStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Phase-L 的 ScheduleRepository 實作，只走 Room。
 *
 * Phase-C 時僅需替換此類別，Feature 層零改動（SYNC-000）。
 */
class DefaultScheduleRepository @Inject constructor(
    private val scheduleDao: ScheduleDao,
    private val recordDao: ScheduleRecordDao
) : ScheduleRepository {

    // ── Schedule 模板 ──────────────────────────────────

    override fun getAllSchedules(childId: String): Flow<List<Schedule>> =
        scheduleDao.getAllSchedules(childId).map { list -> list.map { it.toModel() } }

    override fun getEnabledSchedules(childId: String): Flow<List<Schedule>> =
        scheduleDao.getEnabledSchedules(childId).map { list -> list.map { it.toModel() } }

    override suspend fun getScheduleById(id: String): Schedule? =
        scheduleDao.getById(id)?.toModel()

    override suspend fun insertSchedule(schedule: Schedule): Result<Unit> = runCatching {
        scheduleDao.insert(schedule.toEntity())
    }

    override suspend fun updateSchedule(schedule: Schedule): Result<Unit> = runCatching {
        scheduleDao.update(schedule.toEntity())
    }

    override suspend fun deleteSchedule(id: String): Result<Unit> = runCatching {
        scheduleDao.deleteById(id)
    }

    // ── ScheduleRecord 紀錄 ────────────────────────────

    override fun getRecordsByDateRange(startMs: Long, endMs: Long): Flow<List<ScheduleRecord>> =
        recordDao.getRecordsByDateRange(startMs, endMs).map { list -> list.map { it.toModel() } }

    override fun getRecordsByScheduleId(scheduleId: String): Flow<List<ScheduleRecord>> =
        recordDao.getRecordsByScheduleId(scheduleId).map { list -> list.map { it.toModel() } }

    override suspend fun insertRecord(record: ScheduleRecord): Result<Unit> = runCatching {
        recordDao.insert(record.toEntity())
    }

    override suspend fun updateRecordStatus(recordId: String, status: ScheduleRecordStatus): Result<Unit> =
        runCatching {
            val existing = recordDao.getById(recordId)
                ?: throw IllegalArgumentException("找不到紀錄 $recordId")
            recordDao.update(existing.copy(status = status.name))
        }

    override suspend fun updateRecord(record: ScheduleRecord): Result<Unit> = runCatching {
        recordDao.update(record.toEntity())
    }
}
