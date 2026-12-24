plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.huangli"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.huangli"
        minSdk = 26
        targetSdk = 37
        versionCode = 91
        versionName = "0.36.8"
        buildConfigField("String", "BACKEND_URL", "\"https://hl.srzxkj.com\"")
        buildConfigField("Boolean", "ALLOW_SELF_UPDATE", "true")
        buildConfigField("Boolean", "IS_PLAY_CHANNEL", "false")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    flavorDimensions += "channel"
    productFlavors {
        create("official") {
            dimension = "channel"
            isDefault = true
            applicationId = "com.example.huangli"
            buildConfigField("Boolean", "ALLOW_SELF_UPDATE", "true")
            buildConfigField("Boolean", "IS_PLAY_CHANNEL", "false")
            ndk {
                abiFilters += "arm64-v8a"
            }
        }
        create("play") {
            dimension = "channel"
            applicationId = "com.srzxkj.huangli"
            targetSdk = 36
            buildConfigField("Boolean", "ALLOW_SELF_UPDATE", "false")
            buildConfigField("Boolean", "IS_PLAY_CHANNEL", "true")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "FULL"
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

    androidResources {
        noCompress += listOf("tflite", "fb", "pb", "binarypb", "bincfg", "lstm_model", "conv_model")
    }

    packaging {
        jniLibs {
            // Compress .so inside direct-download official APKs (~9.9 MB); overridden to false on 'play' AAB below for Google Play 16 KB page-size compliance.
            useLegacyPackaging = true
        }
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
        resources.excludes += "/META-INF/INDEX.LIST"
    }
}

androidComponents {
    onVariants(selector().withFlavor("channel" to "play")) { variant ->
        variant.packaging.jniLibs.useLegacyPackaging.set(false)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.08.00")

    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.work:work-runtime:2.11.2")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("cn.6tail:tyme4j:1.5.1")
    implementation("cn.6tail:lunar:1.7.7")
    implementation("androidx.exifinterface:exifinterface:1.4.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("com.android.installreferrer:installreferrer:2.2")
    implementation("com.google.mlkit:text-recognition-chinese:16.0.1")
    "playImplementation"("com.google.android.play:app-update-ktx:2.1.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
