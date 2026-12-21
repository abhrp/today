plugins {
  kotlin("multiplatform")
  id("com.android.kotlin.multiplatform.library")
  id("app.cash.sqldelight")
}

kotlin {
  android {
    namespace = "com.abhrp.today.cache"
    compileSdk = AppConfig.compileSdk
    minSdk = AppConfig.minSdk
    withHostTest {}
  }

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "cache"
    }
  }

  jvmToolchain {
    languageVersion.set(JavaLanguageVersion.of("17"))
  }

  sourceSets {
    commonMain.dependencies {
      implementation(project(":shared:common"))
      implementation(project(":shared:data"))

      implementation(Deps.kotlinSerialization)
      implementation(Deps.Coroutines.core)
      implementation(Deps.Tools.datetime)
      implementation(Deps.Sql.runtime)
      implementation(Deps.Sql.coroutines)
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(Deps.Coroutines.test)
    }
    androidMain.dependencies {
      implementation(Deps.Sql.android)
    }
    getByName("androidHostTest").dependencies {
      implementation(Deps.Sql.jvm)
    }
    iosMain.dependencies {
      implementation(Deps.Sql.ios)
    }
  }
}

sqldelight {
  databases {
    create("TodayDatabase") {
      packageName.set("com.abhrp.today.cache")
      // Snapshots of each released schema version (N.db). verifyMigrations checks that applying
      // the .sqm migrations to them yields the current schema.
      schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
      verifyMigrations.set(true)
    }
  }
}

// Check the .sqm migrations against the schema snapshots on every `./gradlew test`, which is what
// CI runs; SQLDelight only hooks the check into `check` by itself.
tasks.named("test") {
  dependsOn("verifySqlDelightMigration")
}
