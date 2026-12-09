plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.roborazzi)
}

kotlin {
    explicitApi()
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    androidLibrary {
        namespace = "com.senalflow.ui"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        androidResources { enable = true }
        withHostTest { isIncludeAndroidResources = true }
    }
    if (providers.gradleProperty("senalflow.ios").orNull != "false") {
        iosArm64()
        iosSimulatorArm64()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":tokens"))
            api(libs.compose.material3)
            implementation(libs.compose.material3.adaptive)
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":testing"))
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
            implementation(libs.robolectric)
            implementation(libs.junit)
            implementation(libs.androidx.core)
            implementation(libs.androidx.compose.ui.test.junit4)
            implementation(libs.androidx.compose.ui.test.manifest)
        }
    }
}

roborazzi {
    outputDir.set(file("screenshots"))
}
