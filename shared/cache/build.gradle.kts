plugins {
  kotlin("multiplatform")
  id("com.android.library")
  id("app.cash.sqldelight")
}

kotlin {
  androidTarget()

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "cache"
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:common"))
      implementation(project(":shared:data"))

      implementation(Deps.kotlinSerialization)
      implementation(Deps.Coroutines.core)
      implementation(Deps.Tools.datetime)
      implementation(Deps.Sql.runtime)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
    }
    androidMain.dependencies {
      implementation(Deps.Sql.android)
    }
    androidUnitTest.dependencies {
      implementation(Deps.Sql.jvm)
    }
    iosMain.dependencies {
      implementation(Deps.Sql.ios)
    }
  }
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  namespace = "com.abhrp.today.cache"

  defaultConfig {
    minSdk = AppConfig.minSdk
  }
}

sqldelight {
  databases {
    create("TodayDatabase") {
      packageName.set("com.abhrp.today.cache")
    }
  }
}
