import PluginVersions.sqlDelightVersion
import Versions.appCompatVersion
import Versions.composeActiviyVersion
import Versions.composeCoilVersion
import Versions.composeVersion
import Versions.coroutinesVersion
import Versions.dateTimeVersion
import Versions.firebaseBOMVersion
import Versions.jUnitEspressoCore
import Versions.jUnitExtVersion
import Versions.koinVersion
import Versions.kotlinSerializationVersion
import Versions.ktorVersion
import Versions.loggingLibVersion
import Versions.pagingComposeVersion

object Deps {
  val kotlinSerialization by lazy { "org.jetbrains.kotlinx:kotlinx-serialization-core:$kotlinSerializationVersion" }

  val kotlinSerializationJson by lazy { "org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinSerializationVersion" }

  object DI {
    val koinCore by lazy { "io.insert-koin:koin-core:$koinVersion" }
    val koinAndroid by lazy { "io.insert-koin:koin-android:$koinVersion" }
    val koinComposeViewModel by lazy { "io.insert-koin:koin-compose-viewmodel:$koinVersion" }
    val koinTest by lazy { "io.insert-koin:koin-test:$koinVersion" }
  }

  object Coroutines {
    val core by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion" }
    val test by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion" }
  }

  object Tools {
    val htmlParser by lazy { "com.mohamedrejeb.ksoup:ksoup-html:${Versions.htmlParserVersion}" }
    val logging by lazy { "co.touchlab:kermit:$loggingLibVersion" }
    val datetime by lazy { "org.jetbrains.kotlinx:kotlinx-datetime:$dateTimeVersion" }
    val customTabs by lazy { "androidx.browser:browser:${Versions.browserVersion}" }
  }

  object KtorClient {
    val core by lazy { "io.ktor:ktor-client-core:$ktorVersion" }
    val okhttpEngine by lazy { "io.ktor:ktor-client-okhttp:$ktorVersion" }
    val darwinEngine by lazy { "io.ktor:ktor-client-darwin:$ktorVersion" }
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
    val coroutines by lazy { "app.cash.sqldelight:coroutines-extensions:$sqlDelightVersion" }
  }

  object AndroidX {
    val core by lazy { "androidx.core:core-ktx:${Versions.coreKtxVersion}" }
    val appCompat by lazy { "androidx.appcompat:appcompat:$appCompatVersion" }
  }

  /** Android-only Compose pieces, and multiplatform libraries that are not part of Compose itself. */
  object Compose {
    val activity by lazy { "androidx.activity:activity-compose:$composeActiviyVersion" }
    val coil by lazy { "io.coil-kt.coil3:coil-compose:$composeCoilVersion" }
    // Loads images over the Ktor engine each platform already ships.
    val coilNetwork by lazy { "io.coil-kt.coil3:coil-network-ktor3:$composeCoilVersion" }
    val paging by lazy { "androidx.paging:paging-compose:$pagingComposeVersion" }
  }

  /** Compose Multiplatform. On Android these resolve to the androidx artifacts. */
  object ComposeMultiplatform {
    private const val version = PluginVersions.composeMultiplatformVersion
    val runtime by lazy { "org.jetbrains.compose.runtime:runtime:$version" }
    val foundation by lazy { "org.jetbrains.compose.foundation:foundation:$version" }
    val material by lazy { "org.jetbrains.compose.material:material:$version" }
    val ui by lazy { "org.jetbrains.compose.ui:ui:$version" }
    val uiTest by lazy { "org.jetbrains.compose.ui:ui-test:$version" }
    val resources by lazy { "org.jetbrains.compose.components:components-resources:$version" }
    val navigation by lazy {
      "org.jetbrains.androidx.navigation:navigation-compose:${Versions.multiplatformNavigationVersion}"
    }
    val viewModel by lazy {
      "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:${Versions.multiplatformLifecycleVersion}"
    }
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