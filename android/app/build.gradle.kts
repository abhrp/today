plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
    kotlin("android")
    kotlin("kapt")
    id("dagger.hilt.android.plugin")
}
val composeVersion: String by project
android {
    compileSdk = AppConfig.compileSdk
    buildToolsVersion = AppConfig.buildToolsVersion

    defaultConfig {
        applicationId = AppConfig.applicationId
        minSdk = AppConfig.minSdk
        targetSdk = AppConfig.targetSdk
        versionCode = AppConfig.versionCode
        versionName = AppConfig.versionName
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = composeVersion
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    kapt {
        correctErrorTypes = true
    }
}

val coroutinesVersion = "1.6.2"
val daggerHiltVersion: String by project

dependencies {
    implementation(project(":android:feed"))
    implementation(project(":android:core"))

    implementation(platform(Deps.Firebase.bom))

    implementation(Deps.AndroidX.coreKtx)
    implementation(Deps.AndroidX.appCompat)

    implementation(Deps.Lifecycle.livedata)
    implementation(Deps.Lifecycle.viewModel)
    implementation(Deps.Lifecycle.runtime)

    implementation(Deps.Google.material)

    implementation(Deps.Coroutines.android)

    implementation(Deps.DaggerHilt.android)
    kapt(Deps.DaggerHilt.compiler)

    implementation(Deps.Compose.ui)
    debugImplementation(Deps.Compose.uiTooling)
    implementation(Deps.Compose.uiToolingPreview)
    implementation(Deps.Compose.foundation)
    implementation(Deps.Compose.material)
    implementation(Deps.Compose.googleFonts)
    implementation(Deps.Compose.materialIconsCore)
    implementation(Deps.Compose.materialIconsExt)
    implementation(Deps.Compose.compiler)
    implementation(Deps.Compose.runtime)
    implementation(Deps.Compose.activity)
    implementation(Deps.Compose.navigation)
    implementation(Deps.Compose.hiltNavigation)

    implementation(Deps.Accompanist.systemUiController)

    testImplementation(Deps.Testing.junit)

    androidTestImplementation(Deps.AndroidTest.junit)
    androidTestImplementation(Deps.AndroidTest.espressoCore)
    androidTestImplementation(Deps.AndroidTest.composeUITest)
}
