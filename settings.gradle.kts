pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
  }
}

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention") version "0.7.0"
}

rootProject.name = "Today"
include(":android:app")
include(":shared:remote")
include(":shared:data")
include(":shared:common")
include(":shared:domain")
include(":shared:main")
include(":android:feed")
include(":android:core")
include(":shared:cache")
include(":android:article")
include(":android:browser")
