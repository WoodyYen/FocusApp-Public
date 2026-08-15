plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.nekouibeam.focusapp.feature.schedule"
}

dependencies {
    // 跨模組依賴（DEP-001）
    implementation(project(":core:data"))
    implementation(project(":core:model"))

    // Hilt 依賴注入（CONV-008）
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Lifecycle（collectAsStateWithLifecycle）
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Compose 核心套件
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)

    // 測試套件
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}