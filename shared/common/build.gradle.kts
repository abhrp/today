plugins {
  kotlin("multiplatform")
  id("com.android.library")
  kotlin("plugin.serialization")
}

kotlin {
  androidTarget()

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "common"
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(Deps.kotlinSerialization)
      implementation(Deps.Tools.logging)
      implementation(Deps.Tools.datetime)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
  }
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  namespace = "com.abhrp.today.common"

  defaultConfig {
    minSdk = AppConfig.minSdk
  }
}