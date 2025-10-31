plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.vaccinationmanagementsystem"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.vaccinationmanagementsystem"
        minSdk = 21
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
    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/ASL2.0"
            )
        }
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
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    implementation("me.dm7.barcodescanner:zxing:1.9.8") {
        exclude(group = "com.android.support")            // tránh lôi support-v7 cũ
        exclude(group = "com.google.zxing", module = "core") // tránh trùng ZXing core
    }

    // Dùng ZXing core mới, ổn định hơn
    implementation("com.google.zxing:core:3.5.1")

}