package com.nekouibeam.focusapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

// 定義導航路由名稱
sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    data object Home : Screen("home", "首頁", Icons.Default.Home)
    data object Group : Screen("group", "家庭群組", Icons.Default.Person)
    data object Achievement : Screen("achievement", "成就", Icons.Default.Star)
    data object Settings : Screen("settings", "設定", Icons.Default.Lock)

    // 行事曆不需要出現在底部導航列，所以 icon 為 null
    data object Calendar : Screen("calendar", "行事曆", null)
}

// 底部導航列的按鈕清單
val bottomNavItems = listOf(
    Screen.Home,
    Screen.Group,
    Screen.Achievement,
    Screen.Settings
)