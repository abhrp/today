plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
}

kotlin {
  android {
    namespace = "com.abhrp.today.location"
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
      implementation(Deps.Coroutines.core)
    }
    androidMain.dependencies {
      implementation(Deps.AndroidX.core)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
  }
}
