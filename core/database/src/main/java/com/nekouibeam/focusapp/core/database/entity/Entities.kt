package com.nekouibeam.focusapp.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 群組功能本機模擬用：同一台裝置上可以建立多個「帳號」，切換 active 帳號來模擬雙方互動。 */
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val accountId: String,
    val name: String,
    val createdAt: Long
)

/** 家長/朋友關係。type 對 toAccount 而言：他是 fromAccount 的 CHILD 還是 FRIEND。 */
@Entity(
    tableName = "relationships",
    indices = [Index("fromAccountId"), Index("toAccountId")]
)
data class RelationshipEntity(
    @PrimaryKey val id: String,
    val fromAccountId: String,
    val fromAccountName: String,
    val toAccountId: String,
    val toAccountName: String,
    val type: String,
    val status: String,
    val createdAt: Long
)
