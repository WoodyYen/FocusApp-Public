package com.nekouibeam.focusapp.core.model

data class AppRule(
    val packageName: String,
    val status: AppRuleStatus
)

enum class AppRuleStatus {
    BLACKLIST, WHITELIST, DEFAULT
}
