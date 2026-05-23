plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.lab_122_sas_houda"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.lab_122_sas_houda"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}