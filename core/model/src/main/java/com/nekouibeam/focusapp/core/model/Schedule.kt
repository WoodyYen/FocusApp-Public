package com.nekouibeam.focusapp.core.model

/**
 * 行程排程模板。
 *
 * 採鬧鐘式設定：指定每週重複的星期 + 時:分 時間區段。
 * 也支援單次行程（repeatDays 為空、specificDate 有值）。
 *
 * - 家長可建立行程並設定 [defaultBonus]。
 * - 小孩可建立行程，但 [defaultBonus] 必須為 null。
 */
data class Schedule(
    val id: String,
    val childId: String,
    val createdBy: String,
    val title: String,

    // ⏰ 時間設定（鬧鐘式）
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,

    // 📅 排程模式
    val repeatDays: Set<ScheduleDayOfWeek>,
    val specificDate: Long? = null,

    // 🔔 開關
    val isEnabled: Boolean = true,

    // 🎯 專注模式
    val requiresFocus: Boolean = false,

    // 💰 預設 Bonus（家長設定，每次紀錄繼承此值）
    val defaultBonus: Int? = null,

    // 📊 時間戳（UTC epoch milliseconds）
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * 星期 enum，純 Kotlin 實作（core:model 禁用 Android / java.time API）。
 * 值對應 ISO-8601 週序（Monday = 1）。
 */
enum class ScheduleDayOfWeek(val isoValue: Int) {
    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6),
    SUNDAY(7);

    companion object {
        fun fromIsoValue(value: Int): ScheduleDayOfWeek =
            entries.first { it.isoValue == value }
    }
}
