plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    explicitApi()
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    androidLibrary {
        namespace = "com.senalflow.ui.car"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        androidResources { enable = true }
        withHostTest { isIncludeAndroidResources = true }
    }

    sourceSets {
        androidMain.dependencies {
            api(project(":tokens"))
            api(libs.car.app)
            api(libs.kotlinx.coroutines.core)
            implementation(libs.androidx.lifecycle.runtime.ktx)
            implementation(libs.androidx.core)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.car.app.testing)
            implementation(libs.robolectric)
            implementation(libs.junit)
            implementation(libs.androidx.core)
        }
    }
}
