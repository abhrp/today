plugins {
  id("com.android.application")
  id("com.google.gms.google-services")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  compileSdk = AppConfig.compileSdk
  compileSdkMinor = AppConfig.compileSdkMinor
  buildToolsVersion = AppConfig.buildToolsVersion
  namespace = "com.abhrp.today.android"

  defaultConfig {
    applicationId = AppConfig.applicationId
    minSdk = AppConfig.minSdk
    targetSdk = AppConfig.targetSdk
    versionCode = AppConfig.versionCode
    versionName = AppConfig.versionName
  }

  buildTypes {
    getByName("release") {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

dependencies {
  implementation(project(":android:article"))
  implementation(project(":android:browser"))
  implementation(project(":android:feed"))
  implementation(project(":android:saved"))
  implementation(project(":android:core"))
  implementation(project(":shared:common"))
  implementation(project(":shared:main"))

  implementation(platform(Deps.Firebase.bom))

  implementation(Deps.AndroidX.coreKtx)
  implementation(Deps.AndroidX.appCompat)

  implementation(Deps.Lifecycle.livedata)
  implementation(Deps.Lifecycle.viewModel)
  implementation(Deps.Lifecycle.runtime)

  implementation(Deps.Google.material)

  implementation(Deps.Coroutines.android)

  implementation(Deps.Compose.ui)
  debugImplementation(Deps.Compose.uiTooling)
  implementation(Deps.Compose.uiToolingPreview)
  implementation(Deps.Compose.foundation)
  implementation(Deps.Compose.material)
  implementation(Deps.Compose.googleFonts)
  implementation(Deps.Compose.materialIconsCore)
  implementation(Deps.Compose.materialIconsExt)
  implementation(Deps.Compose.runtime)
  implementation(Deps.Compose.activity)
  implementation(Deps.Compose.navigation)
  implementation(Deps.DI.koinAndroid)
  implementation(Deps.DI.koinCompose)

  testImplementation(Deps.Testing.junit)
  testImplementation(Deps.DI.koinTest)
  // Types named in KoinGraphTest.
  testImplementation(Deps.KtorClient.core)
  testImplementation(Deps.Sql.runtime)

  androidTestImplementation(Deps.AndroidTest.junit)
  androidTestImplementation(Deps.AndroidTest.espressoCore)
  androidTestImplementation(Deps.AndroidTest.composeUITest)
}
