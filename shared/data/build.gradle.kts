plugins {
  kotlin("multiplatform")
  id("com.android.library")
}

kotlin {
  androidTarget()

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "data"
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:domain"))
      implementation(project(":shared:common"))
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
    }
  }
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  namespace = "com.abhrp.today.data"

  defaultConfig {
    minSdk = AppConfig.minSdk
  }
}