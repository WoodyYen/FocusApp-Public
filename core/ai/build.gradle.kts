plugins {
    id("java-library")
    alias(libs.plugins.jetbrains.kotlin.jvm)
}

dependencies {
    // 之後可以在這裡加入 AI 相關的 SDK 或 network 模組
    // implementation(project(":core:network"))
}
