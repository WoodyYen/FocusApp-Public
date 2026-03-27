plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android) // 必須加！這樣才能寫 Kotlin 程式碼
    alias(libs.plugins.ksp)            // Room 需要的代碼生成編譯器
    alias(libs.plugins.room.plugin)    // Room 官方設定插件
}

android {
    namespace = "com.nekouibeam.focusapp.core.database"
    compileSdk = 34 // 修正為標準寫法

    defaultConfig {
        minSdk = 26 // 建議設為 26 (Android 8.0)，對現代 Java 時間格式支援度較好

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // 1. 跨模組依賴：認識自家的資料結構 (Task, FocusSession)
    implementation(project(":core:model"))

    // 2. Room 資料庫套件
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // 3. 測試套件
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // 注意：我幫你移除了 appcompat 和 material 等 UI 套件，保持資料層純淨！
}
room {
    schemaDirectory("$projectDir/schemas")
}