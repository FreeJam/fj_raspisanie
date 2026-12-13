import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.freejam.raspisanie"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.freejam.raspisanie"
        minSdk = 26
        targetSdk = 37
        versionCode = 22
        versionName = "1.2.12"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Две редакции: admin (с кнопками ПОИСК/ФИЛЬТРЫ/ОБНОВИТЬ внизу) и public (без них).
    flavorDimensions += "edition"
    productFlavors {
        create("admin") {
            dimension = "edition"
            buildConfigField("boolean", "ADMIN_ACTIONS", "true")
        }
        create("public") {
            dimension = "edition"
            applicationId = "com.freejam.raspisanie.public"
            buildConfigField("boolean", "ADMIN_ACTIONS", "false")
        }
    }

    val keystoreFile = File("C:/artik/keys/freejam-release.jks")
    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = keystoreFile
                storePassword = "cydjjGgb5wrP2KppoaoGNnDcBCcwLk7j"
                keyAlias = "freejam"
                keyPassword = "cydjjGgb5wrP2KppoaoGNnDcBCcwLk7j"
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            if (keystoreFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.animation)

    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
}
