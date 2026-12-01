plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mytv.launcher"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mytv.launcher"
        minSdk = 28
        targetSdk = 28
        versionCode = 1
        versionName = "0.1"
    }

    // Постоянный ключ подписи: чтобы новую версию можно было ставить поверх старой
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// Никаких внешних библиотек: приложение лёгкое и без лишних зависимостей
