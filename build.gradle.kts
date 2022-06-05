buildscript {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    dependencies {
        classpath(kotlin("gradle-plugin", version = PluginVersions.kotlinVersion))
        classpath(kotlin("serialization", version = PluginVersions.kotlinVersion))
        classpath("com.android.tools.build:gradle:${PluginVersions.gradleVersion}")
        classpath("com.google.gms:google-services:${PluginVersions.googleServicesVersion}")
        classpath("com.squareup.sqldelight:gradle-plugin:${PluginVersions.sqlDelightVersion}")
        classpath("com.codingfeline.buildkonfig:buildkonfig-gradle-plugin:${PluginVersions.buildKonfigVersion}")
        classpath("com.google.dagger:hilt-android-gradle-plugin:${PluginVersions.daggerHiltVersion}")
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
