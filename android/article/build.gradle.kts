import Versions.composeCompilerVersion

plugins {
  id("com.android.library")
  id("kotlin-android")
  kotlin("kapt")
  id("dagger.hilt.android.plugin")
}

kotlin {
  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }
}

android {
  compileSdk = AppConfig.compileSdk
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android.article"

  defaultConfig {
    minSdk = AppConfig.minSdk
    targetSdk = AppConfig.targetSdk

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = composeCompilerVersion
  }

  kotlinOptions {
    jvmTarget = JavaVersion.VERSION_17.toString()
  }

  kapt {
    correctErrorTypes = true
  }
}

dependencies {
  implementation(project(":shared:common"))
  implementation(project(":shared:main"))
  implementation(project(":android:core"))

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
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.compiler)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.activity)
  implementation(Deps.Compose.navigation)
  implementation(Deps.Compose.hiltNavigation)
  implementation(Deps.Compose.paging)
  implementation(Deps.Tools.htmlText)

  implementation(Deps.Tools.datetime)

  testImplementation(Deps.Testing.junit)

  androidTestImplementation(Deps.AndroidTest.junit)
  androidTestImplementation(Deps.AndroidTest.espressoCore)
  androidTestImplementation(Deps.AndroidTest.composeUITest)
}