plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
  kotlin("plugin.serialization")
}

kotlin {
  android {
    namespace = "com.abhrp.today.common"
    compileSdk = AppConfig.compileSdk
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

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

