plugins {
  kotlin("multiplatform")
  id("com.android.library")
  kotlin("kapt")
  id("dagger.hilt.android.plugin")
}

kotlin {
  android()

  listOf(
    iosX64(),
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "main"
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
        configurations["kapt"].dependencies.add(project.dependencies.create(Deps.DaggerHilt.compiler))
        implementation(Deps.DI.kodeInAndroidCore)
        implementation(Deps.DaggerHilt.android)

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
  namespace = "com.abhrp.today.main"

  defaultConfig {
    minSdk = AppConfig.minSdk
    targetSdk = AppConfig.targetSdk
  }
}