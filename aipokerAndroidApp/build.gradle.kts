plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    compileSdk = 34
    namespace = "com.aipoker.app"

    defaultConfig {
        applicationId = "com.aipoker.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":aipoker"))
    implementation(project(":core"))
    implementation(project(":core-render-android"))
    implementation(Dependencies.androidXCoreKtx)
    implementation(Dependencies.androidxAppcompat)
}
