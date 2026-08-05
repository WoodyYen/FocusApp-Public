package com.nekouibeam.focusapp.core.data.repository

import com.nekouibeam.focusapp.core.model.RelationshipStatus
import com.nekouibeam.focusapp.core.model.RelationshipType
import com.nekouibeam.focusapp.core.model.UserRole
import com.nekouibeam.focusapp.core.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 使用者身分的唯一窗口。單一裝置本機模擬多帳號：
 * 註冊只需要名字（＝建立一個本機帳號並設為 active），
 * 角色由 AccountRepository 目前 active 帳號的關係算出——對外有已成立的 CHILD 關係就是家長。
 */
interface SessionRepository {
    val session: Flow<UserSession>

    /** 完成註冊：建立本機帳號（只需要名字）並設為目前使用的帳號。 */
    suspend fun register(name: String): Result<Unit>
}

@Singleton
class DefaultSessionRepository @Inject constructor(
    private val accountRepository: AccountRepository,
    private val relationshipRepository: RelationshipRepository
) : SessionRepository {

    override val session: Flow<UserSession> = combine(
        accountRepository.activeAccountId,
        accountRepository.observeAccounts(),
        relationshipRepository.observeMyRelationships()
    ) { activeId, accounts, relationships ->
        val activeAccount = accounts.find { it.accountId == activeId }
        val isParent = activeId != null && relationships.any {
            it.fromAccountId == activeId &&
                it.type == RelationshipType.CHILD &&
                it.status == RelationshipStatus.ACCEPTED
        }
        UserSession(
            userId = activeId.orEmpty(),
            name = activeAccount?.name,
            role = if (isParent) UserRole.PARENT else UserRole.CHILD
        )
    }

    override suspend fun register(name: String): Result<Unit> = runCatching {
        accountRepository.createAccount(name)
        Unit
    }
}
