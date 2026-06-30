package com.nekouibeam.focusapp.core.model

data class WishItem(
    val id: String,
    val name: String,
    val link: String,
    val requiredCoins: Int,
    val status: WishStatus
)

enum class WishStatus {
    PENDING, APPROVED, REJECTED, EXCHANGED
}
