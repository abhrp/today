import PluginVersions.daggerHiltVersion
import PluginVersions.sqlDelightVersion
import Versions.accompanistVersion
import Versions.androidLifecycleVersion
import Versions.composeVersion
import Versions.coroutinesVersion
import Versions.dateTimeVersion
import Versions.flipperVersion
import Versions.kodeInVersion
import Versions.kotlinSerializationVersion
import Versions.ktorVersion
import Versions.loggingLibVersion
import Versions.soloaderVersion

object Deps {
  val javaxInject by lazy { "javax.inject:javax.inject:1" }
  val kotlinSerialization by lazy { "org.jetbrains.kotlinx:kotlinx-serialization-core:$kotlinSerializationVersion" }

  object DI {
    val kodeInCore by lazy { "org.kodein.di:kodein-di:$kodeInVersion" }
    val kodeInAndroidCore by lazy { "org.kodein.di:kodein-di-framework-android-core:$kodeInVersion" }
  }

  object Coroutines {
    val core by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion" }
    val android by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutinesVersion" }
  }

  object Tools {
    val htmlText by lazy { "com.github.ireward:compose-html:1.0.2" }
    val logging by lazy { "co.touchlab:kermit:$loggingLibVersion" }
    val datetime by lazy { "org.jetbrains.kotlinx:kotlinx-datetime:$dateTimeVersion" }
    val flipper by lazy { "com.facebook.flipper:flipper:$flipperVersion" }
    val flipperNetwork by lazy { "com.facebook.flipper:flipper-network-plugin:$flipperVersion" }
    val flipperNoop by lazy { "com.facebook.flipper:flipper-noop:$flipperVersion" }
    val soloader by lazy { "com.facebook.soloader:soloader:$soloaderVersion" }
  }

  object KtorClient {
    val core by lazy { "io.ktor:ktor-client-core:$ktorVersion" }
    val okhttpEngine by lazy { "io.ktor:ktor-client-okhttp:$ktorVersion" }
    val serialization by lazy { "io.ktor:ktor-client-serialization:$ktorVersion" }
    val serializationJson by lazy { "io.ktor:ktor-serialization-kotlinx-json:$ktorVersion" }
    val contentNegotiation by lazy { "io.ktor:ktor-client-content-negotiation:$ktorVersion" }
    val logging by lazy { "io.ktor:ktor-client-logging:$ktorVersion" }
  }

  object Sql {
    val runtime by lazy { "com.squareup.sqldelight:runtime:$sqlDelightVersion" }
    val android by lazy { "com.squareup.sqldelight:android-driver:$sqlDelightVersion" }
    val ios by lazy { "com.squareup.sqldelight:native-driver:$sqlDelightVersion" }
  }

  object AndroidX {
    val coreKtx by lazy { "androidx.core:core-ktx:1.8.0" }
    val appCompat by lazy { "androidx.appcompat:appcompat:1.4.2" }
  }

  object Lifecycle {
    val livedata by lazy { "androidx.lifecycle:lifecycle-livedata-ktx:$androidLifecycleVersion" }
    val viewModel by lazy { "androidx.lifecycle:lifecycle-viewmodel-ktx:$androidLifecycleVersion" }
    val runtime by lazy { "androidx.lifecycle:lifecycle-runtime-ktx:$androidLifecycleVersion" }
  }

  object Google {
    val material by lazy { "com.google.android.material:material:1.6.1" }
  }

  object DaggerHilt {
    val android by lazy { "com.google.dagger:hilt-android:$daggerHiltVersion" }
    val compiler by lazy { "com.google.dagger:hilt-android-compiler:$daggerHiltVersion" }
  }

  object Compose {
    val ui by lazy { "androidx.compose.ui:ui:$composeVersion" }
    val uiTooling by lazy { "androidx.compose.ui:ui-tooling:$composeVersion" }
    val foundation by lazy { "androidx.compose.foundation:foundation:$composeVersion" }
    val material by lazy { "androidx.compose.material:material:$composeVersion" }
    val materialIconsCore by lazy { "androidx.compose.material:material-icons-core:$composeVersion" }
    val materialIconsExt by lazy { "androidx.compose.material:material-icons-extended:$composeVersion" }
    val uiToolingPreview by lazy { "androidx.compose.ui:ui-tooling-preview:$composeVersion" }
    val compiler by lazy { "androidx.compose.compiler:compiler:$composeVersion" }
    val runtime by lazy { "androidx.compose.runtime:runtime:$composeVersion" }
    val activity by lazy { "androidx.activity:activity-compose:1.4.0" }
    val navigation by lazy { "androidx.navigation:navigation-compose:2.4.2" }
    val hiltNavigation by lazy { "androidx.hilt:hilt-navigation-compose:1.0.0" }
    val googleFonts by lazy { "androidx.compose.ui:ui-text-google-fonts:$composeVersion" }
    val coil by lazy { "io.coil-kt:coil-compose:2.1.0" }
    val paging by lazy { "androidx.paging:paging-compose:1.0.0-alpha15" }
  }

  object Accompanist {
    val systemUiController by lazy { "com.google.accompanist:accompanist-systemuicontroller:$accompanistVersion" }
  }

  object Testing {
    val junit by lazy { "junit:junit:4.13.2" }
  }

  object AndroidTest {
    val junit by lazy { "androidx.test.ext:junit:1.1.3" }
    val composeUITest by lazy { "androidx.compose.ui:ui-test-junit4:$composeVersion" }
    val espressoCore by lazy { "androidx.test.espresso:espresso-core:3.4.0" }
  }

  object Firebase {
    val bom by lazy { "com.google.firebase:firebase-bom:30.1.0" }
  }

}