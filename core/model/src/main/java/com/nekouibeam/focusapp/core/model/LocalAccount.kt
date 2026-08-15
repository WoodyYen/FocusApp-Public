package com.nekouibeam.focusapp.core.model

/**
 * 本機模擬用的帳號（單一裝置模擬兩個帳號互動，不接真的後端）。
 * accountId 是顯示用的短碼（如 112306），跟 Figma 一致。
 */
data class LocalAccount(
    val accountId: String,
    val name: String
)
