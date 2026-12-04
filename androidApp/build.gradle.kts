import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

android {
    namespace = "com.steeplesoft.giftbook"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.steeplesoft.giftbook"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    sourceSets {
        getByName("main") {
            res.directories.add("../composeApp/src/androidMain/res")
        }
        getByName("androidTest") {
            manifest.srcFile("../composeApp/src/androidInstrumentedTest/AndroidManifest.xml")
            java.directories.add("../composeApp/src/androidInstrumentedTest/kotlin")
        }
    }

    testOptions {
        managedDevices {
            localDevices {
                create("pixel9ProXlApi35") {
                    device = "Pixel 9 Pro XL"
                    apiLevel = 35
                    systemImageSource = "google"
                }
                create("pixel7") {
                    device = "Pixel 7"
                    apiLevel = 33
                    systemImageSource = "google"
                }
            }
        }
    }

    androidResources {
        localeFilters += "en"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
    implementation(libs.decompose)
    implementation(libs.koin.core)
    implementation(libs.koin.android)

    androidTestImplementation(libs.compose.ui.test.junit4.android)
    androidTestImplementation(libs.core.ktx)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
}
