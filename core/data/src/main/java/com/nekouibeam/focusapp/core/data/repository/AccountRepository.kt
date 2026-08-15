package com.nekouibeam.focusapp.core.data.repository

import com.nekouibeam.focusapp.core.data.mapper.toModel
import com.nekouibeam.focusapp.core.database.dao.AccountDao
import com.nekouibeam.focusapp.core.database.entity.AccountEntity
import com.nekouibeam.focusapp.core.datastore.UserSessionDataSource
import com.nekouibeam.focusapp.core.model.LocalAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本機模擬多帳號（群組功能測試用）。所有帳號都存在同一台裝置的 Room 裡，
 * 「切換帳號」只是換 active 指標，不是真的登入登出。
 */
interface AccountRepository {
    fun observeAccounts(): Flow<List<LocalAccount>>
    val activeAccountId: Flow<String?>
    suspend fun createAccount(name: String): LocalAccount
    suspend fun switchActive(accountId: String)
}

@Singleton
class DefaultAccountRepository @Inject constructor(
    private val accountDao: AccountDao,
    private val activeAccountDataSource: UserSessionDataSource
) : AccountRepository {

    override fun observeAccounts(): Flow<List<LocalAccount>> =
        accountDao.observeAll().map { list -> list.map { it.toModel() } }

    override val activeAccountId: Flow<String?> = activeAccountDataSource.activeAccountId

    override suspend fun createAccount(name: String): LocalAccount {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "請輸入名字" }
        val entity = AccountEntity(
            accountId = generateAccountId(),
            name = trimmed,
            createdAt = System.currentTimeMillis()
        )
        accountDao.insert(entity)
        activeAccountDataSource.setActiveAccount(entity.accountId)
        return entity.toModel()
    }

    override suspend fun switchActive(accountId: String) {
        activeAccountDataSource.setActiveAccount(accountId)
    }

    /** 6 位數字帳號，跟群組 Figma 的顯示格式（例如 112306）一致。 */
    private fun generateAccountId(): String = (100000..999999).random().toString()
}
