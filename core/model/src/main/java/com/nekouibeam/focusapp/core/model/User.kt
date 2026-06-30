package com.nekouibeam.focusapp.core.model

data class User(
    val userId: String,
    val role: UserRole,
    val babyCoins: Int
)

enum class UserRole {
    PARENT, CHILD
}
