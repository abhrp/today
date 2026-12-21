plugins {
  kotlin("multiplatform")
  id("com.android.library")
  id("com.google.devtools.ksp")
  id("dagger.hilt.android.plugin")
}

kotlin {
  androidTarget()

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      // Swift module name for the iOS app: `import TodayShared`.
      baseName = "TodayShared"
      // SQLDelight's native driver calls the system SQLite library.
      linkerOpts.add("-lsqlite3")
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:common"))
      implementation(project(":shared:domain"))
      implementation(project(":shared:data"))
      implementation(project(":shared:remote"))
      implementation(project(":shared:cache"))
      implementation(Deps.DI.kodeInCore)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
    androidMain.dependencies {
      implementation(Deps.DI.kodeInAndroidCore)
      implementation(Deps.DaggerHilt.android)
    }
  }
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  namespace = "com.abhrp.today.main"

  defaultConfig {
    minSdk = AppConfig.minSdk
  }
}

dependencies {
  add("kspAndroid", Deps.DaggerHilt.compiler)
}