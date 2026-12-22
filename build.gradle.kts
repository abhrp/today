import java.net.URI

buildscript {
  repositories {
    mavenCentral()
    maven(url = "https://jitpack.io")
    google()
  }
  dependencies {
    classpath(kotlin("gradle-plugin", version = PluginVersions.kotlinVersion))
    classpath(kotlin("serialization", version = PluginVersions.kotlinVersion))
    classpath("com.android.tools.build:gradle:${PluginVersions.gradleVersion}")
    classpath("com.google.gms:google-services:${PluginVersions.googleServicesVersion}")
    classpath("app.cash.sqldelight:gradle-plugin:${PluginVersions.sqlDelightVersion}")
    classpath("com.codingfeline.buildkonfig:buildkonfig-gradle-plugin:${PluginVersions.buildKonfigVersion}")
    classpath("org.jetbrains.compose:compose-gradle-plugin:${PluginVersions.composeMultiplatformVersion}")
    classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:${PluginVersions.kotlinVersion}")
  }
}

allprojects {
  repositories {
    mavenCentral()
    maven(url = "https://jitpack.io")
    google()
  }
}

// The KMP Android library plugin names its unit test task testAndroidHostTest and registers no
// `test` task, so `./gradlew test` would skip the shared modules. Keep that command complete.
subprojects {
  pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
    tasks.register("test") {
      group = "verification"
      description = "Runs the Android host (JVM) tests of this shared module."
      dependsOn(tasks.matching { it.name == "testAndroidHostTest" })
    }
  }
}

tasks.register("clean", Delete::class) {
  delete(rootProject.layout.buildDirectory)
}
