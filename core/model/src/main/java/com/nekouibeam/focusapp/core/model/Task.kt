package com.nekouibeam.focusapp.core.model

import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val priority: Int = 0 // 0: 低, 1: 中, 2: 高
)