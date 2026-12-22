plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.kilitekrani.deneme"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kilitekrani.deneme"
        minSdk = 34
        targetSdk = 35
        versionCode = 1
        versionName = "deneme-1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.media3:media3-exoplayer:1.5.1")
}
