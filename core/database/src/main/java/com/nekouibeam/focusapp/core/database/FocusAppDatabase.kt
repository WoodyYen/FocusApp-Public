package com.nekouibeam.focusapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nekouibeam.focusapp.core.database.dao.ScheduleDao
import com.nekouibeam.focusapp.core.database.dao.ScheduleRecordDao
import com.nekouibeam.focusapp.core.database.entity.ScheduleEntity
import com.nekouibeam.focusapp.core.database.entity.ScheduleRecordEntity

/**
 * FocusApp 的 Room Database。
 *
 * ARCHITECTURE_SPEC §6：database 名稱 `focus_app.db`，version 1。
 * 其他隊友後續可在 entities 陣列中追加自己的 Entity（如 TaskEntity）。
 * 目前 Entity 皆使用基本型別，不需要 @TypeConverters。
 */
@Database(
    entities = [
        ScheduleEntity::class,
        ScheduleRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class FocusAppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun scheduleRecordDao(): ScheduleRecordDao
}
