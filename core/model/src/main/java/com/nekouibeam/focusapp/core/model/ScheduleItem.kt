package com.nekouibeam.focusapp.core.model

data class ScheduleItem(
    val id: String,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val requiresParentApproval: Boolean,
    val rewardCoins: Int,
    val status: ScheduleStatus
)

enum class ScheduleStatus {
    PENDING, COMPLETED, APPROVED
}
