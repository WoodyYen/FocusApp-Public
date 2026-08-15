package com.nekouibeam.focusapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nekouibeam.focusapp.core.database.dao.ScheduleDao
import com.nekouibeam.focusapp.core.database.dao.ScheduleRecordDao
import com.nekouibeam.focusapp.core.database.entity.ScheduleEntity
import com.nekouibeam.focusapp.core.database.entity.ScheduleRecordEntity
import com.nekouibeam.focusapp.core.database.dao.AccountDao
import com.nekouibeam.focusapp.core.database.dao.RelationshipDao
import com.nekouibeam.focusapp.core.database.entity.AccountEntity
import com.nekouibeam.focusapp.core.database.entity.RelationshipEntity

@Database(
    entities = [
        ScheduleEntity::class,
        ScheduleRecordEntity::class,
        AccountEntity::class,
        RelationshipEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FocusAppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun scheduleRecordDao(): ScheduleRecordDao
    abstract fun accountDao(): AccountDao
    abstract fun relationshipDao(): RelationshipDao
}
