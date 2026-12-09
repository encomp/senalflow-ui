plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

// Test support for apps that use senalflow-ui: still screenshots under reduced motion. Android host tests only.
kotlin {
    explicitApi()
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    androidLibrary {
        namespace = "com.senalflow.ui.testing"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
    }

    sourceSets {
        androidMain.dependencies {
            api(project(":components"))
            api(libs.roborazzi)
            api(libs.roborazzi.compose)
            api(libs.robolectric)
        }
    }
}
