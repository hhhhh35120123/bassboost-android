plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.wachirawit.bassboost"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.wachirawit.bassboost"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            // เซ็นด้วย debug key เพื่อให้ติดตั้งเองได้ทันที (ไม่ได้ไว้ลง Play Store)
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
