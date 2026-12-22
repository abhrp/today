plugins {
  kotlin("multiplatform")
  kotlin("plugin.serialization")
  id("com.android.kotlin.multiplatform.library")
  id("org.jetbrains.compose")
  id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
  android {
    namespace = "com.abhrp.today.ui.core"
    compileSdk {
      version = release(AppConfig.compileSdk) { minorApiLevel = AppConfig.compileSdkMinor }
    }
    minSdk = AppConfig.minSdk
    // Compose resources reach the APK as Android assets.
    androidResources { enable = true }
    withHostTest {}
  }

  iosArm64()
  iosSimulatorArm64()

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:common"))
      // ViewState and error messages are expressed in domain errors.
      api(project(":shared:domain"))
      // What every screen is written with, so feature modules only add what is their own.
      api(Deps.ComposeMultiplatform.runtime)
      api(Deps.ComposeMultiplatform.foundation)
      api(Deps.ComposeMultiplatform.material)
      api(Deps.ComposeMultiplatform.ui)
      api(Deps.ComposeMultiplatform.resources)
      api(Deps.ComposeMultiplatform.navigation)
      // Type-safe navigation routes are @Serializable.
      implementation(Deps.kotlinSerialization)
      implementation(Deps.Coroutines.core)
      implementation(Deps.Tools.datetime)
      implementation(Deps.Compose.coil)
      implementation(Deps.Compose.coilNetwork)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
    androidMain.dependencies {
      implementation(Deps.Tools.customTabs)
      implementation(Deps.Compose.activity)
    }
  }
}

compose.resources {
  // Strings, fonts and images for all screens live here.
  publicResClass = true
  packageOfResClass = "com.abhrp.today.ui.core.resources"
  generateResClass = always
}
