package com.nekouibeam.focusapp.core.model

import java.time.LocalDateTime

data class FocusSession(
    val id: String = UUID.randomUUID().toString(),
    val startTime: LocalDateTime,
    val durationSeconds: Long,
    val taskId: String? = null // 關聯到的任務 ID
)