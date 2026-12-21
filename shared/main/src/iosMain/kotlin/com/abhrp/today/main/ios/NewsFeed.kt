package com.abhrp.today.main.ios

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.main.di.mainDI
import com.abhrp.today.main.interactors.get_news.GetNewsInteractor
import org.kodein.di.instance

/** A feed entry in plain types, so Swift does not need the shared entity modules. */
data class Headline(
  val itemId: String,
  val articleId: String,
  val title: String,
  val section: String,
  val imageUrl: String,
)

/**
 * Entry point for the iOS app. Suspend functions are exported to Swift as async functions;
 * a failed request is thrown as an error.
 */
class NewsFeed {
  private val getNews: GetNewsInteractor by mainDI.instance()

  @Throws(Exception::class)
  suspend fun page(pageNo: Int): List<Headline> =
    when (val result = getNews.execute(pageNo)) {
      is ResultState.Success -> result.data?.newsItems.orEmpty().map {
        Headline(
          itemId = it.itemId,
          articleId = it.id,
          title = it.title,
          section = it.sectionName,
          imageUrl = it.imageUrl,
        )
      }
      is ResultState.Error -> throw IllegalStateException(result.error)
    }
}
