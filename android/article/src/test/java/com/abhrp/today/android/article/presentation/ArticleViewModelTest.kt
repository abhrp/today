package com.abhrp.today.android.article.presentation

import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.entities.news_feed.NewsItem
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleViewModelTest {

  private class FakeGetArticle : GetArticleInteractor {
    val requestedIds = mutableListOf<String>()
    var result: ResultState<ArticleResponse> = ResultState.Error("offline")
    override suspend fun execute(id: String): ResultState<ArticleResponse> {
      requestedIds += id
      return result
    }
  }

  private class MissingNewsItem : GetNewsItemFromCacheInteractor {
    override suspend fun getNewsItem(itemId: String): NewsItem? = null
  }

  private val getArticle = FakeGetArticle()
  private val viewModel = ArticleViewModel(getArticle, MissingNewsItem(), ArticleViewMapper())

  @Test
  fun feedItemMissingFromCacheEmitsErrorInsteadOfCrashing() = runTest {
    val states = viewModel.fetchArticle(itemId = "evicted-item").toList()

    assertTrue(states.first() is ViewState.Loading)
    val last = states.last()
    assertTrue(last is ViewState.Error)
    assertTrue(last.error!!.contains("no longer available"))
    assertTrue(getArticle.requestedIds.isEmpty())
  }

  @Test
  fun explicitArticleIdSkipsCacheLookup() = runTest {
    val states = viewModel.fetchArticle(itemId = "evicted-item", articleId = "world/2026/dec/20/story").toList()

    assertEquals(listOf("world/2026/dec/20/story"), getArticle.requestedIds)
    assertEquals("offline", states.last().error)
  }

  @Test
  fun noIdsEmitsError() = runTest {
    val states = viewModel.fetchArticle().toList()
    assertTrue(states.last() is ViewState.Error)
  }

  @Test
  fun errorWithoutMessageStillRendersError() = runTest {
    getArticle.result = ResultState.Error(null)

    val last = viewModel.fetchArticle(articleId = "world/2026/dec/20/story").toList().last()

    // Before the fix a null message fell through to the mapper and became ViewState.Empty,
    // which renders nothing.
    assertTrue(last is ViewState.Error)
    assertTrue(!last.error.isNullOrBlank())
  }
}
