import Versions.composeCompilerVersion

plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.android")
  kotlin("kapt")
  id("dagger.hilt.android.plugin")
  id("kotlin-parcelize")
}

kotlin {
  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }
}

android {
  compileSdk = AppConfig.compileSdk
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android.browser"

  defaultConfig {
    minSdk = AppConfig.minSdk
    targetSdk = AppConfig.targetSdk

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  kotlinOptions {
    jvmTarget = JavaVersion.VERSION_17.toString()
    freeCompilerArgs = listOf(
      "-opt-in=kotlin.RequiresOptIn"
    )
  }

  buildFeatures {
    compose = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = composeCompilerVersion
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kapt {
    correctErrorTypes = true
  }
}

dependencies {
  implementation(project(":shared:common"))
  implementation(project(":android:core"))

  implementation(Deps.javaxInject)
  implementation(Deps.Coroutines.android)

  implementation(Deps.Compose.ui)
  implementation(Deps.Compose.uiToolingPreview)
  implementation(Deps.Compose.foundation)
  implementation(Deps.Compose.material)
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.materialIconsExt)
  implementation(Deps.Compose.googleFonts)
  implementation(Deps.Compose.compiler)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.coil)
  implementation(Deps.Compose.navigation)

  implementation(Deps.DaggerHilt.android)
  kapt(Deps.DaggerHilt.compiler)

  implementation(Deps.Tools.datetime)

  implementation(Deps.Accompanist.systemUiController)

  debugImplementation(Deps.Compose.uiTooling)
}