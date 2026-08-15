package com.nekouibeam.focusapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nekouibeam.focusapp.core.database.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow

/**
 * Schedule 模板的 DAO。
 * 查詢回傳 Flow（DB-002），寫入為 suspend fun。
 */
@Dao
interface ScheduleDao {

    /** 取得指定小孩所有行程（含停用的） */
    @Query("SELECT * FROM schedules WHERE childId = :childId ORDER BY startHour, startMinute")
    fun getAllSchedules(childId: String): Flow<List<ScheduleEntity>>

    /** 取得指定小孩所有啟用的行程 */
    @Query("SELECT * FROM schedules WHERE childId = :childId AND isEnabled = 1 ORDER BY startHour, startMinute")
    fun getEnabledSchedules(childId: String): Flow<List<ScheduleEntity>>

    /** 單筆查詢 */
    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getById(id: String): ScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: ScheduleEntity)

    @Update
    suspend fun update(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteById(id: String)
}
