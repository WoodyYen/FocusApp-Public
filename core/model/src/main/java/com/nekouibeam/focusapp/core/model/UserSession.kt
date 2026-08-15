package com.nekouibeam.focusapp.core.model

/**
 * 目前扮演哪個帳號（本機模擬多帳號）。
 * role 不是選出來的，是從關係算出來的：對外有任一筆已成立（ACCEPTED）的 CHILD 關係就是家長。
 */
data class UserSession(
    val userId: String,
    val name: String?,
    val role: UserRole
) {
    val isRegistered: Boolean get() = name != null
}
