import PluginVersions.daggerHiltVersion
import PluginVersions.sqlDelightVersion
import Versions.accompanistVersion
import Versions.androidLifecycleVersion
import Versions.appCompatVersion
import Versions.composeActiviyVersion
import Versions.composeCoilVersion
import Versions.composeHiltNavigationVersion
import Versions.composeMaterialIconsVersion
import Versions.composeMaterialVersion
import Versions.composeNavigationVersion
import Versions.composeRuntimeVersion
import Versions.composeUiVersion
import Versions.composeVersion
import Versions.coreKtxVersion
import Versions.coroutinesVersion
import Versions.dateTimeVersion
import Versions.firebaseBOMVersion
import Versions.flipperVersion
import Versions.jUnitEspressoCore
import Versions.jUnitExtVersion
import Versions.kodeInVersion
import Versions.kotlinSerializationVersion
import Versions.ktorVersion
import Versions.loggingLibVersion
import Versions.materialVersion
import Versions.pagingComposeVersion
import Versions.securityCryptoVersion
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
    val test by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion" }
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
    val mock by lazy { "io.ktor:ktor-client-mock:$ktorVersion" }
  }

  object Sql {
    val runtime by lazy { "app.cash.sqldelight:runtime:$sqlDelightVersion" }
    val android by lazy { "app.cash.sqldelight:android-driver:$sqlDelightVersion" }
    val ios by lazy { "app.cash.sqldelight:native-driver:$sqlDelightVersion" }
    val jvm by lazy { "app.cash.sqldelight:sqlite-driver:$sqlDelightVersion" }
  }

  object AndroidX {
    val coreKtx by lazy { "androidx.core:core-ktx:$coreKtxVersion" }
    val appCompat by lazy { "androidx.appcompat:appcompat:$appCompatVersion" }
    val securityCrypto by lazy { "androidx.security:security-crypto:$securityCryptoVersion" }
  }

  object Lifecycle {
    val livedata by lazy { "androidx.lifecycle:lifecycle-livedata-ktx:$androidLifecycleVersion" }
    val viewModel by lazy { "androidx.lifecycle:lifecycle-viewmodel-ktx:$androidLifecycleVersion" }
    val runtime by lazy { "androidx.lifecycle:lifecycle-runtime-ktx:$androidLifecycleVersion" }
  }

  object Google {
    val material by lazy { "com.google.android.material:material:$materialVersion" }
  }

  object DaggerHilt {
    val android by lazy { "com.google.dagger:hilt-android:$daggerHiltVersion" }
    val compiler by lazy { "com.google.dagger:hilt-android-compiler:$daggerHiltVersion" }
  }

  object Compose {
    val ui by lazy { "androidx.compose.ui:ui:$composeUiVersion" }
    val uiTooling by lazy { "androidx.compose.ui:ui-tooling:$composeUiVersion" }
    val foundation by lazy { "androidx.compose.foundation:foundation:$composeVersion" }
    val material by lazy { "androidx.compose.material:material:$composeMaterialVersion" }
    val materialIconsCore by lazy { "androidx.compose.material:material-icons-core:$composeMaterialIconsVersion" }
    val materialIconsExt by lazy { "androidx.compose.material:material-icons-extended:$composeMaterialIconsVersion" }
    val uiToolingPreview by lazy { "androidx.compose.ui:ui-tooling-preview:$composeUiVersion" }
    // compiler dependency removed — Kotlin 2.x uses the Compose Compiler Gradle plugin
    val runtime by lazy { "androidx.compose.runtime:runtime:$composeRuntimeVersion" }
    val activity by lazy { "androidx.activity:activity-compose:$composeActiviyVersion" }
    val navigation by lazy { "androidx.navigation:navigation-compose:$composeNavigationVersion" }
    val hiltNavigation by lazy { "androidx.hilt:hilt-navigation-compose:$composeHiltNavigationVersion" }
    val googleFonts by lazy { "androidx.compose.ui:ui-text-google-fonts:$composeUiVersion" }
    val coil by lazy { "io.coil-kt:coil-compose:$composeCoilVersion" }
    val paging by lazy { "androidx.paging:paging-compose:$pagingComposeVersion" }
    val pagingTesting by lazy { "androidx.paging:paging-testing:$pagingComposeVersion" }
  }

  object Accompanist {
    val systemUiController by lazy { "com.google.accompanist:accompanist-systemuicontroller:$accompanistVersion" }
  }

  object Testing {
    val junit by lazy { "junit:junit:4.13.2" }
  }

  object AndroidTest {
    val junit by lazy { "androidx.test.ext:junit:$jUnitExtVersion" }
    val composeUITest by lazy { "androidx.compose.ui:ui-test-junit4:$composeVersion" }
    val espressoCore by lazy { "androidx.test.espresso:espresso-core:$jUnitEspressoCore" }
  }

  object Firebase {
    val bom by lazy { "com.google.firebase:firebase-bom:$firebaseBOMVersion" }
  }

}