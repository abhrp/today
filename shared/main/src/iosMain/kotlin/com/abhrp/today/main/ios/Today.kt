package com.abhrp.today.main.ios

import com.abhrp.today.common.utils.AppDateFormatter
import com.abhrp.today.main.api.ArticleReader
import com.abhrp.today.main.api.FeedSource
import com.abhrp.today.main.api.Links
import com.abhrp.today.main.api.SavedArticles
import com.abhrp.today.main.api.apiModule
import com.abhrp.today.main.di.sharedModules
import org.koin.core.Koin
import org.koin.dsl.koinApplication

/**
 * Entry point for the iOS app (`Today.shared` in Swift). Suspend functions are exported to Swift
 * as async functions; failures are thrown as AppError.
 */
object Today {
  val feed: FeedSource get() = IosGraph.koin.get()
  val articles: ArticleReader get() = IosGraph.koin.get()
  val saved: SavedArticles by lazy { IosGraph.koin.get() }
  val links: Links get() = IosGraph.koin.get()

  /** Today's date as the header shows it, e.g. "21 Dec 2026". */
  fun currentDate(): String = AppDateFormatter.getCurrentFormattedDate()
}

/** The shared graph for iOS, in its own Koin context so no global state is involved. */
internal object IosGraph {
  val koin: Koin by lazy { koinApplication { modules(sharedModules() + apiModule()) }.koin }
}
