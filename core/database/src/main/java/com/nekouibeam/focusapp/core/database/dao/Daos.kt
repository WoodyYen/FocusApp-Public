package com.nekouibeam.focusapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.nekouibeam.focusapp.core.database.entity.AccountEntity
import com.nekouibeam.focusapp.core.database.entity.RelationshipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE accountId = :id")
    suspend fun getById(id: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AccountEntity)
}

@Dao
interface RelationshipDao {
    /** 跟這個帳號有關的所有關係（不管他是發出邀請還是收到邀請的那一方）。 */
    @Query("SELECT * FROM relationships WHERE fromAccountId = :accountId OR toAccountId = :accountId ORDER BY createdAt DESC")
    fun observeInvolving(accountId: String): Flow<List<RelationshipEntity>>

    @Query("SELECT * FROM relationships WHERE id = :id")
    suspend fun getById(id: String): RelationshipEntity?

    @Query("SELECT * FROM relationships WHERE fromAccountId = :fromId AND toAccountId = :toId LIMIT 1")
    suspend fun findExisting(fromId: String, toId: String): RelationshipEntity?

    @Upsert
    suspend fun upsert(entity: RelationshipEntity)
}
