import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    kotlin("plugin.serialization")
    id("com.squareup.sqldelight")
    id("com.codingfeline.buildkonfig")
}

val localProperties = gradleLocalProperties(rootDir)
val apiKey: String = localProperties.getProperty("API_KEY")
val baseURL: String = localProperties.getProperty("BASE_URL")
val basePath: String = localProperties.getProperty("BASE_PATH")

kotlin {
    android()
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "remote"
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":shared:common"))
                implementation(project(":shared:data"))

                implementation(Deps.Coroutines.core)
                implementation(Deps.kotlinSerialization)

                implementation(Deps.KtorClient.core)
                implementation(Deps.KtorClient.okhttpEngine)
                implementation(Deps.KtorClient.serialization)
                implementation(Deps.KtorClient.serializationJson)
                implementation(Deps.KtorClient.contentNegotiation)
                implementation(Deps.KtorClient.logging)

                implementation(Deps.kodeinDI)
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
        val androidMain by getting
        val androidTest by getting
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
    defaultConfig {
        minSdk = AppConfig.minSdk
        targetSdk = AppConfig.targetSdk
    }
}

buildkonfig {
    packageName = "com.abhrp.today.remote"

    defaultConfigs {
        buildConfigField(STRING, "API_KEY", apiKey)
        buildConfigField(STRING, "BASE_URL", baseURL)
        buildConfigField(STRING, "BASE_PATH", basePath)
    }
}
