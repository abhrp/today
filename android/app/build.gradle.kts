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
  implementation(project(":ui:app"))
  implementation(project(":shared:common"))
  implementation(project(":shared:main"))

  implementation(platform(Deps.Firebase.bom))

  implementation(Deps.AndroidX.appCompat)

  implementation(Deps.Compose.activity)
  implementation(Deps.DI.koinAndroid)

  testImplementation(Deps.Testing.junit)
  testImplementation(project(":ui:core"))
  testImplementation(Deps.DI.koinTest)
  // Types named in KoinGraphTest.
  testImplementation(Deps.KtorClient.core)
  testImplementation(Deps.Sql.runtime)

  androidTestImplementation(Deps.AndroidTest.junit)
  androidTestImplementation(Deps.AndroidTest.espressoCore)
  androidTestImplementation(Deps.AndroidTest.composeUITest)
}
