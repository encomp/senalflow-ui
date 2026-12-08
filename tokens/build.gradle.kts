plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    explicitApi()
    @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
    abiValidation()

    androidLibrary {
        namespace = "com.senalflow.ui.tokens"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        androidResources { enable = true }
    }
    if (providers.gradleProperty("senalflow.ios").orNull != "false") {
        iosArm64()
        iosSimulatorArm64()
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.material3)
            implementation(libs.compose.resources)
        }
    }
}

compose.resources {
    packageOfResClass = "com.senalflow.ui.tokens.resources"
}
