plugins {
  kotlin("multiplatform")
  id("com.android.library")
  id("app.cash.sqldelight")
}

kotlin {
  androidTarget()

  listOf(
    iosX64(),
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
    val commonMain by getting {
      dependencies {
        implementation(project(":shared:common"))
        implementation(project(":shared:data"))

        implementation(Deps.kotlinSerialization)
        implementation(Deps.Coroutines.core)
        implementation(Deps.Tools.datetime)
        implementation(Deps.Sql.runtime)
      }
    }
    val commonTest by getting {
      dependencies {
        implementation(kotlin("test"))
      }
    }
    val androidMain by getting {
      dependencies {
        implementation(Deps.Sql.android)
      }
    }
    val androidUnitTest by getting
    val iosX64Main by getting
    val iosArm64Main by getting
    val iosSimulatorArm64Main by getting
    val iosMain by creating {
      dependsOn(commonMain)
      iosX64Main.dependsOn(this)
      iosArm64Main.dependsOn(this)
      iosSimulatorArm64Main.dependsOn(this)

      dependencies {
        implementation(Deps.Sql.ios)
      }
    }
    val iosX64Test by getting
    val iosArm64Test by getting
    val iosSimulatorArm64Test by getting
    val iosTest by creating {
      dependsOn(commonTest)
      iosX64Test.dependsOn(this)
      iosArm64Test.dependsOn(this)
      iosSimulatorArm64Test.dependsOn(this)
    }
  }
}

android {
  compileSdk = AppConfig.compileSdk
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
