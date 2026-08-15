package com.nekouibeam.focusapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nekouibeam.focusapp.core.database.entity.ScheduleRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * ScheduleRecord（每次行程紀錄）的 DAO。
 */
@Dao
interface ScheduleRecordDao {

    /** 取得指定排程模板的所有紀錄 */
    @Query("SELECT * FROM schedule_records WHERE scheduleId = :scheduleId ORDER BY date DESC")
    fun getRecordsByScheduleId(scheduleId: String): Flow<List<ScheduleRecordEntity>>

    /** 取得指定日期範圍內的所有紀錄（行事曆用） */
    @Query("SELECT * FROM schedule_records WHERE date BETWEEN :startMs AND :endMs ORDER BY date")
    fun getRecordsByDateRange(startMs: Long, endMs: Long): Flow<List<ScheduleRecordEntity>>

    /** 單筆查詢 */
    @Query("SELECT * FROM schedule_records WHERE id = :id")
    suspend fun getById(id: String): ScheduleRecordEntity?

    /** 取得某排程在某天的紀錄（避免重複建立） */
    @Query("SELECT * FROM schedule_records WHERE scheduleId = :scheduleId AND date = :date LIMIT 1")
    suspend fun getByScheduleIdAndDate(scheduleId: String, date: Long): ScheduleRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ScheduleRecordEntity)

    @Update
    suspend fun update(record: ScheduleRecordEntity)
}
