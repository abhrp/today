plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
}

kotlin {
  android {
    namespace = "com.abhrp.today.main"
    compileSdk = AppConfig.compileSdk
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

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
      // sharedModules() returns Koin modules, so apps get Koin through this module.
      api(Deps.DI.koinCore)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
    androidMain.dependencies {
      implementation(Deps.DI.koinAndroid)
    }
    getByName("androidHostTest").dependencies {
      implementation(Deps.Coroutines.test)
      implementation(Deps.Sql.jvm)
      implementation(Deps.KtorClient.core)
      implementation(Deps.KtorClient.mock)
    }
  }
}
