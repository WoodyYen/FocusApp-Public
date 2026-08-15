package com.nekouibeam.focusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nekouibeam.focusapp.ui.FocusAppMainScreen
import dagger.hilt.android.AndroidEntryPoint

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // 使用 Surface 確保有正確的背景顏色與基礎容器
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FocusAppMainScreen()
                }
            }
        }
    }
}
