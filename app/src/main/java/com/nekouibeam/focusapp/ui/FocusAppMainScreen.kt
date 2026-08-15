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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel

import com.nekouibeam.focusapp.feature.schedule.ScheduleScreen
import com.nekouibeam.focusapp.feature.group.GroupRoute
import com.nekouibeam.focusapp.feature.auth.AuthScreen
import com.nekouibeam.focusapp.feature.settings.SettingsRoute
import com.nekouibeam.focusapp.feature.group.GroupViewModel
import com.nekouibeam.focusapp.feature.group.GroupUiState

@Composable
fun FocusAppMainScreen() {
    val navController = rememberNavController()

    // 監測 Session 狀態
    val groupViewModel: GroupViewModel = hiltViewModel()
    val uiState by groupViewModel.uiState.collectAsStateWithLifecycle()

    val isRegistered = when (val state = uiState) {
        is GroupUiState.Content -> state.myAccountId.isNotEmpty()
        else -> true // Loading 時先不擋，避免閃爍
    }

    Scaffold(
        bottomBar = { FocusBottomBar(navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // 原有的導航內容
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
                // 讀書間 (改為群組)
                composable(Screen.Space.route) { GroupRoute() }
                // 成就
                composable(Screen.Achievement.route) { PlaceholderScreen("成就頁面") }
                // 設定
                composable(Screen.Settings.route) { SettingsRoute() }
                // 行事曆
                composable(Screen.Calendar.route) {
                    ScheduleScreen()
                }
            }

            // 如果未註冊，覆蓋一個註冊畫面
            if (!isRegistered) {
                AuthScreen()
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
