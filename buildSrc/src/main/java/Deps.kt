import Versions.coroutinesVersion
import Versions.kodeInVersion
import Versions.kotlinSerializationVersion
import Versions.ktorVersion

object Deps {
  val kotlinSerialization by lazy { "org.jetbrains.kotlinx:kotlinx-serialization-core:$kotlinSerializationVersion" }
  val kodeinDI by lazy { "org.kodein.di:kodein-di:$kodeInVersion" }

  object Coroutines {
    val core by lazy { "org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion" }
  }

  object KtorClient {
    val core by lazy { "io.ktor:ktor-client-core:$ktorVersion" }
    val serialization by lazy { "io.ktor:ktor-client-serialization:$ktorVersion" }
    val serializationJson by lazy { "io.ktor:ktor-serialization-kotlinx-json:$ktorVersion" }
    val contentNegotiation by lazy { "io.ktor:ktor-client-content-negotiation:$ktorVersion" }
    val logging by lazy { "io.ktor:ktor-client-logging:$ktorVersion" }
  }
}