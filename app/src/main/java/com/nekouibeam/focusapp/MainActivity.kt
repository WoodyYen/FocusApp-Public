package com.nekouibeam.focusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import com.nekouibeam.focusapp.ui.FocusAppMainScreen
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
// 記得 import 你們的 Theme (通常會自動生成在 ui.theme 資料夾下)
// import com.nekouibeam.focusapp.ui.theme.FocusAppTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // 雿輻 Surface 蝣箔??迤蝣箇??憿?蝷捆??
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

