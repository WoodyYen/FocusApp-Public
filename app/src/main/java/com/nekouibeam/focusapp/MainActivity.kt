package com.nekouibeam.focusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
// 記得 import 你們的 Theme (通常會自動生成在 ui.theme 資料夾下)
// import com.nekouibeam.focusapp.ui.theme.FocusAppTheme
import com.nekouibeam.focusapp.ui.FocusAppMainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // FocusAppTheme {
            FocusAppMainScreen()
            // }
        }
    }
}