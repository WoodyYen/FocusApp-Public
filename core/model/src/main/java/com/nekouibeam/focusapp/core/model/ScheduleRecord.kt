package com.nekouibeam.focusapp.core.model

/**
 * 每次行程發生的紀錄。
 *
 * 由 [Schedule] 模板在特定日期產生。
 * 狀態機：PENDING → COMPLETED → VERIFIED（發放 Bonus）。
 */
data class ScheduleRecord(
    val id: String,
    val scheduleId: String,
    val date: Long,

    // 📋 完成狀態
    val status: ScheduleRecordStatus = ScheduleRecordStatus.PENDING,

    // 💰 Bonus（繼承自 Schedule.defaultBonus，可個別調整）
    val bonus: Int? = null,
    val isBonusApproved: Boolean = false,
    val isBonusDistributed: Boolean = false,

    // 💰 Extra Bonus（家長事後追加）
    val extraBonus: Int? = null,
    val isExtraBonusDistributed: Boolean = false,

    // 📊 時間戳（UTC epoch milliseconds）
    val createdAt: Long
)

/**
 * 行程紀錄狀態。
 *
 * ```
 * PENDING → [小孩完成] → COMPLETED → [家長驗收] → VERIFIED（發放 Bonus）
 * VERIFIED 為終態，禁止回退。
 * ```
 */
enum class ScheduleRecordStatus {
    PENDING,
    COMPLETED,
    VERIFIED
}
