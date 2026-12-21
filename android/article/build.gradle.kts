plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android.article"

  defaultConfig {
    minSdk = AppConfig.minSdk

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

}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(":shared:common"))
  implementation(project(":shared:domain"))
  implementation(project(":android:core"))

  implementation(Deps.AndroidX.coreKtx)
  implementation(Deps.AndroidX.appCompat)

  implementation(Deps.Lifecycle.livedata)
  implementation(Deps.Lifecycle.viewModel)
  implementation(Deps.Lifecycle.runtime)

  implementation(Deps.Google.material)

  implementation(Deps.Coroutines.android)

  implementation(Deps.Compose.ui)
  debugImplementation(Deps.Compose.uiTooling)
  implementation(Deps.Compose.uiToolingPreview)
  implementation(Deps.Compose.foundation)
  implementation(Deps.Compose.material)
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.materialIconsExt)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.activity)
  implementation(Deps.Compose.navigation)
  implementation(Deps.Compose.paging)
  implementation(Deps.DI.koinCompose)
  implementation(Deps.Tools.htmlText)

  implementation(Deps.Tools.datetime)

  testImplementation(Deps.Testing.junit)
  testImplementation(Deps.Coroutines.test)

  androidTestImplementation(Deps.AndroidTest.junit)
  androidTestImplementation(Deps.AndroidTest.espressoCore)
  androidTestImplementation(Deps.AndroidTest.composeUITest)
}
