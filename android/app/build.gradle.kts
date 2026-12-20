plugins {
  id("com.android.application")
  kotlin("android")
  id("com.google.gms.google-services")
  id("com.google.devtools.ksp")
  id("dagger.hilt.android.plugin")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android"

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
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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

}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(":android:article"))
  implementation(project(":android:browser"))
  implementation(project(":android:feed"))
  implementation(project(":android:core"))
  implementation(project(":shared:common"))

  implementation(platform(Deps.Firebase.bom))

  implementation(Deps.AndroidX.coreKtx)
  implementation(Deps.AndroidX.appCompat)

  implementation(Deps.Lifecycle.livedata)
  implementation(Deps.Lifecycle.viewModel)
  implementation(Deps.Lifecycle.runtime)

  implementation(Deps.Google.material)

  implementation(Deps.Coroutines.android)

  implementation(Deps.DaggerHilt.android)
  ksp(Deps.DaggerHilt.compiler)

  implementation(Deps.Compose.ui)
  debugImplementation(Deps.Compose.uiTooling)
  implementation(Deps.Compose.uiToolingPreview)
  implementation(Deps.Compose.foundation)
  implementation(Deps.Compose.material)
  implementation(Deps.Compose.googleFonts)
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.materialIconsExt)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.activity)
  implementation(Deps.Compose.navigation)
  implementation(Deps.Compose.hiltNavigation)

  debugImplementation(Deps.Tools.flipper)
  debugImplementation(Deps.Tools.flipperNetwork)
  debugImplementation(Deps.Tools.soloader)

  releaseImplementation(Deps.Tools.flipperNoop)

  implementation(Deps.Accompanist.systemUiController)

  testImplementation(Deps.Testing.junit)

  androidTestImplementation(Deps.AndroidTest.junit)
  androidTestImplementation(Deps.AndroidTest.espressoCore)
  androidTestImplementation(Deps.AndroidTest.composeUITest)
}
