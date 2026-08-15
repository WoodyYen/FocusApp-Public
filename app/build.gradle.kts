plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    // 1. 唯一識別碼 (Namespace 與 ApplicationId)
    namespace = "com.nekouibeam.focusapp"

    defaultConfig {
        applicationId = "com.nekouibeam.focusapp"
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        vectorDrawables {
            useSupportLibrary = true
        }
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

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // 這裡改用我們在 libs.versions.toml 定義的名稱
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // 👇 把特徵模組引進來！
    implementation(project(":feature:schedule"))
    implementation(project(":feature:focus"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:group"))
    implementation(project(":feature:rewards"))
    implementation(project(":feature:app_management"))
    implementation(project(":feature:dashboard"))
    implementation(project(":feature:settings"))

    // Core 模組
    implementation(project(":core:data"))
    implementation(project(":core:model"))

    // Hilt 依賴注入
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}