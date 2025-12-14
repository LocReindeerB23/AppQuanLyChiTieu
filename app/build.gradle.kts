plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.apptaichinh"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.apptaichinh"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    // Import Firebase BoM (Bill of Materials) để tự quản lý version
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // Thư viện Firestore (Cơ sở dữ liệu)
    implementation("com.google.firebase:firebase-firestore")

    // Thư viện Authentication (Đăng nhập/Đăng ký)
    implementation("com.google.firebase:firebase-auth")

    // Thư viện Analytics (Tùy chọn, Firebase khuyến nghị)
    implementation("com.google.firebase:firebase-analytics")
}