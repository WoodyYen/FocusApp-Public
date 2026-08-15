package com.nekouibeam.focusapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

// 摰儔撠頝舐?迂
sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    data object Home : Screen("home", "擐?", Icons.Default.Home)
<<<<<<< HEAD
    data object Group : Screen("group", "摰嗅滬蝢斤?", Icons.Default.Person)
=======
    data object Space : Screen("space", "蝢斤?", Icons.Default.Person)
>>>>>>> 091fe66a6690bb09e1eca2daec6c74cc58aeb9a8
    data object Achievement : Screen("achievement", "?停", Icons.Default.Star)
    data object Settings : Screen("settings", "閮剖?", Icons.Default.Lock)

    // 銵????閬?曉摨撠???隞?icon ??null
    data object Calendar : Screen("calendar", "銵???, null)
}

// 摨撠????皜
val bottomNavItems = listOf(
    Screen.Home,
    Screen.Group,
    Screen.Achievement,
    Screen.Settings
)
