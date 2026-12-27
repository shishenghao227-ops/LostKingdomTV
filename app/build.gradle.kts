plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.kingdom.tv"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kingdom.tv"
        minSdk = 23
        targetSdk = 28
        versionCode = 2
        versionName = "1.1-TV"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
