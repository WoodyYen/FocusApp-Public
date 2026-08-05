package com.nekouibeam.focusapp.core.database.di

import android.content.Context
import androidx.room.Room
import com.nekouibeam.focusapp.core.database.FocusAppDatabase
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
        Room.databaseBuilder(context, FocusAppDatabase::class.java, "focus_app.db").build()

    @Provides fun provideAccountDao(db: FocusAppDatabase) = db.accountDao()
    @Provides fun provideRelationshipDao(db: FocusAppDatabase) = db.relationshipDao()
}
