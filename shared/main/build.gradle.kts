plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
  // For the iOS framework, which contains the UI and its resources.
  id("org.jetbrains.compose")
  id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
  android {
    namespace = "com.abhrp.today.main"
    compileSdk {
      version = release(AppConfig.compileSdk) { minorApiLevel = AppConfig.compileSdkMinor }
    }
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.all {
      // SQLDelight's native driver calls the system SQLite library.
      linkerOpts.add("-lsqlite3")
    }
    it.binaries.framework {
      // Swift module name for the iOS app: `import TodayShared`.
      baseName = "TodayShared"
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
      implementation(project(":shared:location"))
      // sharedModules() returns Koin modules, so apps get Koin through this module.
      api(Deps.DI.koinCore)
      // The Compose compiler runs on every target and needs the runtime on each.
      implementation(Deps.ComposeMultiplatform.runtime)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
    androidMain.dependencies {
      implementation(Deps.DI.koinAndroid)
    }
    iosMain.dependencies {
      implementation(project(":ui:app"))
      implementation(Deps.ComposeMultiplatform.ui)
    }
    getByName("androidHostTest").dependencies {
      implementation(Deps.Coroutines.test)
      implementation(Deps.Sql.jvm)
      implementation(Deps.KtorClient.core)
      implementation(Deps.KtorClient.mock)
    }
  }
}
