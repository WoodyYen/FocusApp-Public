package com.nekouibeam.focusapp.core.database.di

import android.content.Context
import androidx.room.Room
import com.nekouibeam.focusapp.core.database.FocusAppDatabase
import com.nekouibeam.focusapp.core.database.dao.ScheduleDao
import com.nekouibeam.focusapp.core.database.dao.ScheduleRecordDao
import com.nekouibeam.focusapp.core.database.dao.AccountDao
import com.nekouibeam.focusapp.core.database.dao.RelationshipDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FocusAppDatabase =
        Room.databaseBuilder(
            context,
            FocusAppDatabase::class.java,
            "focus_app.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideScheduleDao(db: FocusAppDatabase): ScheduleDao = db.scheduleDao()

    @Provides
    fun provideScheduleRecordDao(db: FocusAppDatabase): ScheduleRecordDao = db.scheduleRecordDao()

    @Provides
    fun provideAccountDao(db: FocusAppDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideRelationshipDao(db: FocusAppDatabase): RelationshipDao = db.relationshipDao()
}
