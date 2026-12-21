plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
}

kotlin {
  android {
    namespace = "com.abhrp.today.data"
    compileSdk = AppConfig.compileSdk
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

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
      // Store interfaces speak domain types, so remote and cache see them through this module.
      api(project(":shared:domain"))
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
    }
  }
}

