plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.nekouibeam.focusapp.core.data"
}

dependencies {
    // 跨模組依賴（DEP-003）
    implementation(project(":core:model"))
    implementation(project(":core:database"))

    // Hilt 依賴注入（CONV-008）
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Coroutines + Flow
    implementation(libs.androidx.core.ktx)

    // 測試套件
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}