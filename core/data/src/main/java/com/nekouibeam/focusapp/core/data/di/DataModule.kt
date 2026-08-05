package com.nekouibeam.focusapp.core.data.di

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

/**
 * 群組功能目前唯一的 Repository DI 綁定。其他功能（任務、專注、獎勵…）的 Repository
 * 尚未加入，之後有人加時記得一起加進這裡（同一 @Module 檔案，多人合併容易衝突，
 * 請在群組先講一聲）。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindSessionRepository(impl: DefaultSessionRepository): SessionRepository

    @Binds
    abstract fun bindAccountRepository(impl: DefaultAccountRepository): AccountRepository

    @Binds
    abstract fun bindRelationshipRepository(impl: DefaultRelationshipRepository): RelationshipRepository
}
