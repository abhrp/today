pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
  }
}

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Today"
include(":android:app")
include(":shared:remote")
include(":shared:data")
include(":shared:common")
include(":shared:domain")
include(":shared:location")
include(":shared:main")
include(":ui:feed")
include(":ui:app")
include(":ui:core")
include(":shared:cache")
include(":ui:article")
include(":ui:browser")
include(":ui:saved")
include(":ui:search")
include(":ui:settings")
include(":ui:stories")
