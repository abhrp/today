plugins {
  id("com.android.library")
  kotlin("android")
  id("com.google.devtools.ksp")
  id("dagger.hilt.android.plugin")
  id("kotlin-parcelize")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android.core"

  defaultConfig {
    minSdk = AppConfig.minSdk

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    consumerProguardFiles("consumer-rules.pro")
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  buildFeatures {
    compose = true
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    freeCompilerArgs.addAll("-opt-in=kotlin.RequiresOptIn")
  }
}

dependencies {
  implementation(project(":shared:common"))

  implementation(Deps.javaxInject)
  implementation(Deps.Coroutines.android)

  implementation(Deps.Compose.ui)
  implementation(Deps.Compose.uiToolingPreview)
  implementation(Deps.Compose.foundation)
  implementation(Deps.Compose.material)
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.materialIconsExt)
  implementation(Deps.Compose.googleFonts)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.navigation)
  implementation(Deps.Compose.coil)

  implementation(Deps.DaggerHilt.android)
  ksp(Deps.DaggerHilt.compiler)

  implementation(Deps.Tools.datetime)
  implementation(Deps.Tools.customTabs)

  implementation(Deps.Accompanist.systemUiController)

  debugImplementation(Deps.Compose.uiTooling)

  testImplementation(Deps.Testing.junit)
}
