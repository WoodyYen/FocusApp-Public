package com.nekouibeam.focusapp.core.model

data class Relationship(
    val parentId: String,
    val childId: String,
    val status: RelationshipStatus
)

enum class RelationshipStatus {
    PENDING, ACCEPTED
}
