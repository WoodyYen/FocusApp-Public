package com.nekouibeam.focusapp.core.data.mapper

import com.nekouibeam.focusapp.core.database.entity.AccountEntity
import com.nekouibeam.focusapp.core.database.entity.RelationshipEntity
import com.nekouibeam.focusapp.core.model.LocalAccount
import com.nekouibeam.focusapp.core.model.Relationship
import com.nekouibeam.focusapp.core.model.RelationshipStatus
import com.nekouibeam.focusapp.core.model.RelationshipType

/** Entity ↔ domain model 轉換，未知 enum 字串 fallback 至安全預設。 */

fun AccountEntity.toModel() = LocalAccount(accountId, name)

fun RelationshipEntity.toModel() = Relationship(
    id, fromAccountId, fromAccountName, toAccountId, toAccountName,
    type = enumOrDefault(type, RelationshipType.FRIEND),
    status = enumOrDefault(status, RelationshipStatus.PENDING),
    createdAt = createdAt
)

fun Relationship.toEntity() = RelationshipEntity(
    id, fromAccountId, fromAccountName, toAccountId, toAccountName,
    type.name, status.name, createdAt
)

private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, default: T): T =
    runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
