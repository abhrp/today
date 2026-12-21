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
    val commonMain by getting {
      dependencies {
        implementation(project(":shared:common"))
        implementation(project(":shared:domain"))
        implementation(project(":shared:data"))
        implementation(project(":shared:remote"))
        implementation(project(":shared:cache"))
        implementation(Deps.DI.kodeInCore)
      }
    }
    val commonTest by getting {
      dependencies {
        implementation(kotlin("test"))
      }
    }
    val androidMain by getting {
      dependencies {
        implementation(Deps.DI.kodeInAndroidCore)
        implementation(Deps.DaggerHilt.android)
      }
    }
    val androidUnitTest by getting
    val iosArm64Main by getting
    val iosSimulatorArm64Main by getting
    val iosMain by creating {
      dependsOn(commonMain)
      iosArm64Main.dependsOn(this)
      iosSimulatorArm64Main.dependsOn(this)
    }
    val iosArm64Test by getting
    val iosSimulatorArm64Test by getting
    val iosTest by creating {
      dependsOn(commonTest)
      iosArm64Test.dependsOn(this)
      iosSimulatorArm64Test.dependsOn(this)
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