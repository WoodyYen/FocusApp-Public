package com.nekouibeam.focusapp.core.data.di

import com.nekouibeam.focusapp.core.data.repository.ScheduleRepository
import com.nekouibeam.focusapp.core.data.repository.DefaultScheduleRepository
import com.nekouibeam.focusapp.core.data.repository.AccountRepository
import com.nekouibeam.focusapp.core.data.repository.DefaultAccountRepository
import com.nekouibeam.focusapp.core.data.repository.DefaultRelationshipRepository
import com.nekouibeam.focusapp.core.data.repository.DefaultSessionRepository
import com.nekouibeam.focusapp.core.data.repository.RelationshipRepository
import com.nekouibeam.focusapp.core.data.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(impl: DefaultScheduleRepository): ScheduleRepository

    @Binds
    abstract fun bindSessionRepository(impl: DefaultSessionRepository): SessionRepository

    @Binds
    abstract fun bindAccountRepository(impl: DefaultAccountRepository): AccountRepository

    @Binds
    abstract fun bindRelationshipRepository(impl: DefaultRelationshipRepository): RelationshipRepository
}
