package com.nekouibeam.focusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 這是一個臨時的畫面，確認 App 能跑起來
            Text(text = "FocusApp 啟動成功！", modifier = Modifier.fillMaxSize())
        }
    }
}