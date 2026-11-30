plugins {
    id("com.android.application")
}

android {
    namespace = "com.commercialbreakbreak.launcher"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.commercialbreakbreak.launcher"
        // 25 (Android 7.1) so Fire OS 6 boxes (Fire TV Stick 4K, 1st generation) can run it.
        minSdk = 25
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        // No native code, so one APK runs on every TV, 64-bit and 32-bit ARM alike.
    }

    buildTypes {
        release {
            // Release signing and self-updates come with the first release (see docs/development.md).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
