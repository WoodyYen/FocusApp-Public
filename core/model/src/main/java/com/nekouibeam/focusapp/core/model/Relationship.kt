package com.nekouibeam.focusapp.core.model

/**
 * 帳號與帳號之間的關係（由 fromAccount 發起邀請、toAccount 確認）。
 * 對應群組 Figma：type 是「toAccount 對 fromAccount 來說是什麼」——寶貝或朋友。
 *
 * @param fromAccountId   發出邀請的帳號
 * @param toAccountId     被邀請的帳號
 * @param type            CHILD＝toAccount 成為 fromAccount 的寶貝；FRIEND＝互為朋友
 * @param status          PENDING 等待確認；ACCEPTED 已成立；REJECTED 已婉拒（保留紀錄，不刪除）
 */
data class Relationship(
    val id: String,
    val fromAccountId: String,
    val fromAccountName: String,
    val toAccountId: String,
    val toAccountName: String,
    val type: RelationshipType,
    val status: RelationshipStatus,
    val createdAt: Long
)

enum class RelationshipType {
    CHILD, FRIEND
}

enum class RelationshipStatus {
    PENDING, ACCEPTED, REJECTED
}
