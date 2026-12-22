plugins {
  kotlin("multiplatform")
  kotlin("plugin.serialization")
  id("com.android.kotlin.multiplatform.library")
  id("org.jetbrains.compose")
  id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
  android {
    namespace = "com.abhrp.today.ui.app"
    compileSdk {
      version = release(AppConfig.compileSdk) { minorApiLevel = AppConfig.compileSdkMinor }
    }
    minSdk = AppConfig.minSdk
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
      implementation(project(":shared:domain"))
      implementation(project(":ui:core"))
      implementation(project(":ui:feed"))
      implementation(project(":ui:article"))
      implementation(project(":ui:saved"))
      implementation(project(":ui:search"))
      implementation(project(":ui:settings"))
      implementation(project(":ui:browser"))
      implementation(Deps.Coroutines.core)
      implementation(Deps.kotlinSerializationJson)
      // uiModules() returns Koin modules.
      api(Deps.DI.koinCore)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
    }
    // Compose UI tests run on the iOS simulator; on Android they would need a device.
    iosTest.dependencies {
      implementation(Deps.ComposeMultiplatform.uiTest)
    }
  }
}
