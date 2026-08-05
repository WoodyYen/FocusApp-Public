package com.nekouibeam.focusapp.core.data.repository

import com.nekouibeam.focusapp.core.data.mapper.toModel
import com.nekouibeam.focusapp.core.database.dao.AccountDao
import com.nekouibeam.focusapp.core.database.dao.RelationshipDao
import com.nekouibeam.focusapp.core.database.entity.RelationshipEntity
import com.nekouibeam.focusapp.core.model.Relationship
import com.nekouibeam.focusapp.core.model.RelationshipStatus
import com.nekouibeam.focusapp.core.model.RelationshipType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 群組關係（本機模擬兩個帳號互動，不接真的後端）。
 * type 是「toAccount 對 fromAccount 來說是什麼」——寶貝或朋友。
 * ViewModel 只知道 domain model，之後要接真的後端只需要換這個實作。
 */
interface RelationshipRepository {
    /** 跟目前 active 帳號有關的所有關係（自己送出的 + 收到的），新到舊排序。 */
    fun observeMyRelationships(): Flow<List<Relationship>>

    /** 對某個帳號送出邀請，決定對方要成為我的寶貝還是朋友。 */
    suspend fun sendInvite(toAccountId: String, type: RelationshipType): Result<Unit>

    /** 回應收到的邀請。拒絕也保留紀錄（不刪除），收藏夾才看得到「拒絕」。 */
    suspend fun respond(relationshipId: String, accept: Boolean): Result<Unit>
}

@Singleton
class DefaultRelationshipRepository @Inject constructor(
    private val relationshipDao: RelationshipDao,
    private val accountDao: AccountDao,
    private val accountRepository: AccountRepository
) : RelationshipRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMyRelationships(): Flow<List<Relationship>> =
        accountRepository.activeAccountId.flatMapLatest { activeId ->
            if (activeId == null) {
                flowOf(emptyList())
            } else {
                relationshipDao.observeInvolving(activeId)
                    .map { list -> list.map { it.toModel() }.sortedByDescending { it.createdAt } }
            }
        }

    override suspend fun sendInvite(toAccountId: String, type: RelationshipType): Result<Unit> = runCatching {
        val fromId = accountRepository.activeAccountId.first() ?: error("請先完成註冊")
        val trimmedTarget = toAccountId.trim()
        require(trimmedTarget.isNotEmpty()) { "請輸入對方的帳號" }
        require(trimmedTarget != fromId) { "不能邀請自己" }

        val fromAccount = accountDao.getById(fromId) ?: error("找不到你的帳號資料")
        val toAccount = accountDao.getById(trimmedTarget)
            ?: error("找不到這個帳號，請確認對方已經註冊過")

        val existing = relationshipDao.findExisting(fromId, trimmedTarget)
        if (existing != null && existing.status != RelationshipStatus.REJECTED.name) {
            error("已經對這個帳號送出過邀請或已建立關係")
        }

        relationshipDao.upsert(
            RelationshipEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                fromAccountId = fromId,
                fromAccountName = fromAccount.name,
                toAccountId = trimmedTarget,
                toAccountName = toAccount.name,
                type = type.name,
                status = RelationshipStatus.PENDING.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun respond(relationshipId: String, accept: Boolean): Result<Unit> = runCatching {
        val current = relationshipDao.getById(relationshipId) ?: error("找不到這個邀請")
        relationshipDao.upsert(
            current.copy(
                status = if (accept) RelationshipStatus.ACCEPTED.name else RelationshipStatus.REJECTED.name
            )
        )
    }
}
