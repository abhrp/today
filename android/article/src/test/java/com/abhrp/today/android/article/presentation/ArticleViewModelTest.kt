package com.abhrp.today.android.article.presentation

import androidx.lifecycle.SavedStateHandle
import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.navigation.NavParams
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
import org.junit.Rule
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

  // Launched from init on viewModelScope, which needs a Main dispatcher.
  @get:Rule
  val mainDispatcher = MainDispatcherRule()

  private fun viewModel(vararg args: Pair<String, String>) = ArticleViewModel(
    SavedStateHandle(mapOf(*args)),
    getArticle,
    MissingNewsItem(),
    ArticleViewMapper(),
  )

  // No navigation arguments: init emits an error without calling the interactor.
  private val viewModel by lazy { viewModel() }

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

  @Test
  fun loadsOnceFromSavedStateHandleArguments() = runTest {
    val vm = viewModel(NavParams.ARTICLE_ID to "world/2026/dec/20/story")

    assertEquals("offline", vm.state.value.error)
    // Reading state again, as a recreated screen does after rotation, must not fetch again.
    vm.state.value
    assertEquals(listOf("world/2026/dec/20/story"), getArticle.requestedIds)
  }

  @Test
  fun retryFetchesAgain() = runTest {
    val vm = viewModel(NavParams.ARTICLE_ID to "world/2026/dec/20/story")

    vm.retry()

    assertEquals(2, getArticle.requestedIds.size)
  }
}
