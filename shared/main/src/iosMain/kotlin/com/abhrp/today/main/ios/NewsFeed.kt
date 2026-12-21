package com.abhrp.today.main.ios

import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.main.di.sharedModules
import org.koin.core.Koin
import org.koin.dsl.koinApplication

/** A feed entry in plain types, so Swift does not need the shared domain module. */
data class Headline(
  val itemId: String,
  val articleId: String,
  val title: String,
  val section: String,
  val imageUrl: String,
)

/** Thrown to Swift when a feed page cannot be loaded; [reason] names the DomainError. */
class FeedException(val reason: String) : Exception("Could not load the feed: $reason")

/**
 * Entry point for the iOS app. Suspend functions are exported to Swift as async functions;
 * a failed request is thrown as an error.
 */
class NewsFeed {
  private val getNews: GetNewsUseCase = IosGraph.koin.get()

  @Throws(FeedException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun page(pageNo: Int): List<Headline> =
    when (val result = getNews(pageNo)) {
      is Outcome.Success -> result.value.items.map {
        Headline(
          itemId = it.itemId,
          articleId = it.articleId,
          title = it.title,
          section = it.sectionName,
          imageUrl = it.imageUrl,
        )
      }
      is Outcome.Failure -> throw FeedException(result.error.toString())
    }
}

/** The shared graph for iOS, in its own Koin context so no global state is involved. */
internal object IosGraph {
  val koin: Koin by lazy { koinApplication { modules(sharedModules()) }.koin }
}
