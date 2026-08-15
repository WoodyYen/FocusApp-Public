package com.nekouibeam.focusapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.nekouibeam.focusapp.feature.schedule.ScheduleRoute

@Composable
fun FocusAppMainScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { FocusBottomBar(navController) }
    ) { innerPadding ->
        // NavHost 負責根據路由切換畫面
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 首頁 (專注頁面)
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToCalendar = { navController.navigate(Screen.Calendar.route) },
                    onToggleFocusMode = { println("🚀 切換專注模式被點擊了！") }
                )
            }
            // 家庭群組
            composable(Screen.Group.route) { PlaceholderScreen("家庭群組 (家長與小孩關係、收發訊息)") }
            // 成就
            composable(Screen.Achievement.route) { PlaceholderScreen("成就頁面") }
            // 設定
            composable(Screen.Settings.route) { PlaceholderScreen("設定與家長模式") }
            // 行事曆
            composable(Screen.Calendar.route) {
                ScheduleRoute() // 👉 從 feature:schedule 模組注入 ViewModel
            }
        }
    }
}

@Composable
fun HomeScreen(onNavigateToCalendar: () -> Unit, onToggleFocusMode: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = onToggleFocusMode,
            modifier = Modifier.size(200.dp, 60.dp)
        ) {
            Text("開始專注")
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNavigateToCalendar,
            modifier = Modifier.size(200.dp, 60.dp)
        ) {
            Text("前往行事曆")
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun FocusBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(imageVector = screen.icon!!, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        // 避免在導航堆疊中累積太多相同的頁面
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}