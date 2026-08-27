plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.driverapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.driverapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Location services ke liye
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Google Maps ke liye (Naya add kiya hai)
    implementation("com.google.android.gms:play-services-maps:18.2.0")

    // OkHttp (Server par data bhejne ke liye)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    implementation("org.osmdroid:osmdroid-android:6.1.18")
}