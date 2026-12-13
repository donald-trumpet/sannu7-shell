plugins {
    id("com.android.application")
}

android {
    namespace = "com.sannu7.harness"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sannu7.harness"
        minSdk = 26
        targetSdk = 30
        versionCode = 1
        versionName = "1.0-sannu7"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
        debug {
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
}
