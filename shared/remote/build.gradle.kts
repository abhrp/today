import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.BOOLEAN
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
  kotlin("plugin.serialization")
  id("com.codingfeline.buildkonfig")
}

// Read through a provider so Gradle tracks the file for the configuration cache.
val localProperties = Properties().apply {
  providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText.orNull?.let { load(it.reader()) }
}

/**
 * Reads a required secret. Surrounding quotes are dropped: .properties files keep them as part of
 * the value, and BuildKonfig adds its own, so a quoted value would end up inside the URL.
 */
fun requiredLocalProperty(name: String): String =
  localProperties.getProperty(name)?.trim()?.removeSurrounding("\"")
    ?: error("$name is missing from local.properties (see README: Setup)")

val apiKey: String = requiredLocalProperty("API_KEY")
val baseURL: String = requiredLocalProperty("BASE_URL")
val basePath: String = requiredLocalProperty("BASE_PATH")

kotlin {
  android {
    namespace = "com.abhrp.today.remote"
    compileSdk = AppConfig.compileSdk
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "remote"
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:common"))
      implementation(project(":shared:data"))

      implementation(Deps.Coroutines.core)
      implementation(Deps.kotlinSerialization)

      implementation(Deps.KtorClient.core)
      implementation(Deps.KtorClient.serialization)
      implementation(Deps.KtorClient.serializationJson)
      implementation(Deps.KtorClient.contentNegotiation)
      implementation(Deps.KtorClient.logging)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
      implementation(Deps.KtorClient.mock)
    }
    androidMain.dependencies {
      runtimeOnly(Deps.KtorClient.okhttpEngine)
    }
    iosMain.dependencies {
      implementation(Deps.KtorClient.darwinEngine)
    }
  }
}

buildkonfig {
  packageName = "com.abhrp.today.remote"

  defaultConfigs {
    buildConfigField(STRING, "API_KEY", apiKey)
    buildConfigField(STRING, "BASE_URL", baseURL)
    buildConfigField(STRING, "BASE_PATH", basePath)
    // Safe default; Android derives logging from the app's debuggable flag instead.
    buildConfigField(BOOLEAN, "DEBUG", "false")
  }
}
