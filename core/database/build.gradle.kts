plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android) // 必須加！這樣才能寫 Kotlin 程式碼
    alias(libs.plugins.ksp)            // Room 需要的代碼生成編譯器
    alias(libs.plugins.room.plugin)    // Room 官方設定插件
    alias(libs.plugins.hilt)           // Hilt DI
}

android {
    namespace = "com.nekouibeam.focusapp.core.database"
}

dependencies {
    // 1. 跨模組依賴：認識自家的資料結構 (Task, FocusSession)
    implementation(project(":core:model"))

    // 2. Room 資料庫套件
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.core)

    // 3. Hilt 依賴注入
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // 4. 測試套件
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
room {
    schemaDirectory("$projectDir/schemas")
}