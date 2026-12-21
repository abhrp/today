package com.abhrp.today.android.article.presentation

import com.abhrp.today.android.core.navigation.ArticleRoute
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import kotlin.time.Instant
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ArticleViewModelTest {
  /** Feed cache is empty, as after a refresh; every article fetch returns [result]. */
  private class FakeRepository : ArticleRepository {
    val requestedIds = mutableListOf<String>()
    var result: Outcome<Article> = Outcome.Failure(DomainError.Network)

    override suspend fun getArticle(id: String): Outcome<Article> {
      requestedIds += id
      return result
    }

    override suspend fun getFeedItem(itemId: String): NewsItem? = null
  }

  private val repository = FakeRepository()

  // Launched from init on viewModelScope, which needs a Main dispatcher.
  @get:Rule
  val mainDispatcher = MainDispatcherRule()

  private fun viewModel(route: ArticleRoute = ArticleRoute()) = ArticleViewModel(
    route,
    GetArticleUseCase(repository),
    GetFeedItemUseCase(repository),
  )

  // No navigation arguments: init emits an error without fetching.
  private val viewModel by lazy { viewModel() }

  @Test
  fun feedItemMissingFromCacheIsNotFoundInsteadOfCrash() = runTest {
    val states = viewModel.fetchArticle(itemId = "evicted-item").toList()

    assertEquals(ViewState.Loading, states.first())
    assertEquals(ViewState.Error(DomainError.NotFound), states.last())
    assertTrue(repository.requestedIds.isEmpty())
  }

  @Test
  fun explicitArticleIdSkipsCacheLookup() = runTest {
    val states = viewModel.fetchArticle(itemId = "evicted-item", articleId = "world/2026/dec/20/story").toList()

    assertEquals(listOf("world/2026/dec/20/story"), repository.requestedIds)
    assertEquals(ViewState.Error(DomainError.Network), states.last())
  }

  @Test
  fun noIdsIsNotFound() = runTest {
    assertEquals(ViewState.Error(DomainError.NotFound), viewModel.fetchArticle().toList().last())
  }

  @Test
  fun loadedArticleIsMappedForDisplay() = runTest {
    repository.result = Outcome.Success(
      Article(
        id = "world/2026/dec/20/story",
        type = "article",
        title = "Headline",
        body = "<p>body</p>",
        bodyText = "body",
        publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
        lastModified = Instant.parse("2026-12-20T11:00:00Z"),
        publication = "The Guardian",
        sectionName = "World",
        sectionId = "world",
      )
    )

    val last = viewModel.fetchArticle(articleId = "world/2026/dec/20/story").toList().last()

    val article = (last as ViewState.Success).data
    assertEquals("Headline", article.headline)
    assertEquals("World", article.sectionName)
  }

  @Test
  fun loadsOnceFromRoute() = runTest {
    val vm = viewModel(ArticleRoute(articleId = "world/2026/dec/20/story"))

    assertEquals(ViewState.Error(DomainError.Network), vm.state.value)
    // Reading state again, as a recreated screen does after rotation, must not fetch again.
    vm.state.value
    assertEquals(listOf("world/2026/dec/20/story"), repository.requestedIds)
  }

  @Test
  fun retryFetchesAgain() = runTest {
    val vm = viewModel(ArticleRoute(articleId = "world/2026/dec/20/story"))

    vm.retry()

    assertEquals(2, repository.requestedIds.size)
  }
}
