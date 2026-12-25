plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.nexus.agent"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexus.agent"
        minSdk = 26
        targetSdk = 35
        versionCode = 14
        versionName = "1.13.0"
    }

    val ciKeystore = file("nexus-ci.jks")
    signingConfigs {
        if (ciKeystore.exists()) {
            getByName("debug") {
                storeFile = ciKeystore
                storePassword = System.getenv("ANDROID_KEYSTORE_PASS") ?: "nexusagent"
                keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: "nexus"
                keyPassword = System.getenv("ANDROID_KEY_PASS") ?: "nexusagent"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.okhttp)
    implementation(libs.picovoice.porcupine.android)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    debugImplementation(libs.androidx.ui.tooling)
}
