import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

val iosConfig = rootProject.file("iosApp/Configuration/Config.xcconfig")
    .readLines()
    .mapNotNull { line ->
        val parts = line.substringBefore("//").split("=", limit = 2)
        if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
    }
    .toMap()
val uploadStoreFile = providers.environmentVariable("GIFTBOOK_ANDROID_STORE_FILE").orNull
val uploadStorePassword = providers.environmentVariable("GIFTBOOK_ANDROID_STORE_PASSWORD").orNull
val uploadKeyAlias = providers.environmentVariable("GIFTBOOK_ANDROID_KEY_ALIAS").orNull
val uploadKeyPassword = providers.environmentVariable("GIFTBOOK_ANDROID_KEY_PASSWORD").orNull
val hasUploadSigning = listOf(
    uploadStoreFile,
    uploadStorePassword,
    uploadKeyAlias,
    uploadKeyPassword,
).all { !it.isNullOrBlank() }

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
        versionCode = iosConfig.getValue("APP_VERSION_CODE").toInt()
        versionName = iosConfig.getValue("APP_VERSION_NAME")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasUploadSigning) {
            create("release") {
                storeFile = file(requireNotNull(uploadStoreFile))
                storePassword = requireNotNull(uploadStorePassword)
                keyAlias = requireNotNull(uploadKeyAlias)
                keyPassword = requireNotNull(uploadKeyPassword)
            }
        }
    }

    sourceSets {
        getByName("main") {
            res.directories.add("../composeApp/src/androidMain/res")
        }
        getByName("androidTest") {
            manifest.srcFile("../composeApp/src/androidInstrumentedTest/AndroidManifest.xml")
            kotlin.directories.add(file("../composeApp/src/androidInstrumentedTest/kotlin").absolutePath)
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
            if (hasUploadSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    androidTestImplementation(libs.androidx.room.runtime)
    androidTestImplementation(libs.sqlite.bundled)
    androidTestImplementation(libs.kotlinx.datetime)
}
