package com.nekouibeam.focusapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * FocusApp 的 Application 類別。
 * @HiltAndroidApp 是 Hilt 的根，必須存在。
 */
@HiltAndroidApp
class FocusApplication : Application()
