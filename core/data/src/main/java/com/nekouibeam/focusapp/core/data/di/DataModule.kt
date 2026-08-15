package com.nekouibeam.focusapp.core.data.di

import com.nekouibeam.focusapp.core.data.repository.DefaultScheduleRepository
import com.nekouibeam.focusapp.core.data.repository.ScheduleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module：綁定 Repository 介面至 Phase-L 實作。
 * Phase-C 切換時只需替換此綁定（SYNC-000）。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(
        impl: DefaultScheduleRepository
    ): ScheduleRepository
}
