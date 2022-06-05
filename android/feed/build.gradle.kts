plugins {
  id("com.android.library")
  id("kotlin-android")
  kotlin("kapt")
  id("dagger.hilt.android.plugin")
}

val composeVersion: String by project

android {
  compileSdk = 32

  defaultConfig {
    minSdk = 26
    targetSdk = 32

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
  }
  composeOptions {
    kotlinCompilerExtensionVersion = composeVersion
  }
  kotlinOptions {
    jvmTarget = JavaVersion.VERSION_11.toString()
  }
  kapt {
    correctErrorTypes = true
  }
}

val daggerHiltVersion: String by project

dependencies {
  implementation(project(":shared:common"))
  implementation(project(":shared:main"))
  implementation(project(":android:core"))

  implementation("androidx.core:core-ktx:1.8.0")
  implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.4.1")
  implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.4.1")
  implementation("androidx.appcompat:appcompat:1.4.2")
  implementation("com.google.android.material:material:1.6.1")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.4.1")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.2")
  implementation("com.google.dagger:hilt-android:$daggerHiltVersion")
  kapt("com.google.dagger:hilt-android-compiler:$daggerHiltVersion")

  implementation("androidx.compose.ui:ui:$composeVersion")
  // Tooling support (Previews, etc.)
  implementation("androidx.compose.ui:ui-tooling:$composeVersion")
  // Foundation (Border, Background, Box, Image, Scroll, shapes, animations, etc.)
  implementation("androidx.compose.foundation:foundation:$composeVersion")
  // Material Design
  implementation("androidx.compose.material:material:$composeVersion")
  // Material design icons
  implementation("androidx.compose.material:material-icons-core:$composeVersion")
  implementation("androidx.compose.material:material-icons-extended:$composeVersion")
  debugImplementation("androidx.compose.ui:ui-tooling:$composeVersion")
  implementation("androidx.compose.ui:ui-tooling-preview:$composeVersion")
  implementation("androidx.compose.compiler:compiler:$composeVersion")
  implementation("androidx.compose.runtime:runtime:$composeVersion")

  // UI Tests
  androidTestImplementation("androidx.compose.ui:ui-test-junit4:$composeVersion")
  implementation("androidx.activity:activity-compose:1.4.0")
  implementation("androidx.hilt:hilt-navigation-compose:1.0.0")
  implementation("androidx.navigation:navigation-compose:2.4.2")

  testImplementation("junit:junit:4.13.2")
  androidTestImplementation("androidx.test.ext:junit:1.1.3")
  androidTestImplementation("androidx.test.espresso:espresso-core:3.4.0")
}