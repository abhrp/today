package com.abhrp.today.ui.article.presentation

import com.abhrp.today.ui.core.navigation.ArticleRoute
import com.abhrp.today.ui.core.resource.ViewState
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.GetRelatedStoriesUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleViewModelTest {
  /** Feed cache is empty, as after a refresh; every article fetch returns [result]. */
  private class FakeRepository : ArticleRepository {
    val requestedIds = mutableListOf<String>()
    var result: Outcome<Article> = Outcome.Failure(DomainError.Network)

    override suspend fun getArticle(id: String): Outcome<Article> {
      requestedIds += id
      return result
    }

    var relatedRequests = 0
    var related: Outcome<List<NewsItem>> = Outcome.Success(emptyList())

    override suspend fun getRelatedStories(id: String): Outcome<List<NewsItem>> {
      relatedRequests++
      return related
    }

    override suspend fun getFeedItem(itemId: String): NewsItem? = null
  }

  /** Bookmarks held in memory; observeIsSaved follows them like the SQLDelight query does. */
  private class FakeSavedRepository : SavedArticleRepository {
    val ids = MutableStateFlow(emptySet<String>())

    override suspend fun saveArticle(articleId: String, savedAt: Instant) {
      ids.value += articleId
    }

    override suspend fun removeArticle(articleId: String) {
      ids.value -= articleId
    }

    override fun observeSavedArticles(): Flow<List<SavedArticle>> = emptyFlow()
    override fun observeIsSaved(articleId: String): Flow<Boolean> = ids.map { articleId in it }
  }

  private val repository = FakeRepository()
  private val savedRepository = FakeSavedRepository()

  // Launched from init on viewModelScope, which needs a Main dispatcher.
  @BeforeTest
  fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @AfterTest
  fun resetMain() = Dispatchers.resetMain()

  private fun viewModel(route: ArticleRoute = ArticleRoute()) = ArticleViewModel(
    route,
    GetArticleUseCase(repository),
    GetFeedItemUseCase(repository),
    GetRelatedStoriesUseCase(repository),
    ObserveArticleSavedUseCase(savedRepository),
    SaveArticleUseCase(savedRepository),
    RemoveSavedArticleUseCase(savedRepository),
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
    repository.result = Outcome.Success(story)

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

  @Test
  fun toggleSavesTheLoadedArticleAndASecondTapRemovesIt() = runTest {
    repository.result = Outcome.Success(story)
    val vm = viewModel(ArticleRoute(articleId = story.id))
    assertFalse(vm.isSaved.value)

    vm.toggleSaved()
    assertEquals(setOf(story.id), savedRepository.ids.value)
    assertTrue(vm.isSaved.value)

    vm.toggleSaved()
    assertEquals(emptySet<String>(), savedRepository.ids.value)
    assertFalse(vm.isSaved.value)
  }

  @Test
  fun articleOpenedFromAFeedItemIsSavedByItsArticleId() = runTest {
    repository.result = Outcome.Success(story)
    val vm = viewModel(ArticleRoute(itemId = "feed-item-7", articleId = story.id))

    vm.toggleSaved()

    assertEquals(setOf(story.id), savedRepository.ids.value)
  }

  @Test
  fun nothingIsSavedWhenTheArticleFailedToLoad() = runTest {
    val vm = viewModel(ArticleRoute(articleId = story.id)) // repository returns Network failure

    vm.toggleSaved()

    assertEquals(emptySet<String>(), savedRepository.ids.value)
    assertFalse(vm.isSaved.value)
  }

  private fun relatedStory(id: String) =
    NewsItem("item-$id", id, "article", "Title", "", Instant.parse("2026-12-20T10:00:00Z"), "", "World")

  @Test
  fun relatedStoriesAreLoadedOnceAndOnlyWhenAskedFor() = runTest {
    repository.result = Outcome.Success(story)
    repository.related = Outcome.Success((listOf(story.id) + (1..8).map { "related-$it" }).map(::relatedStory))
    val vm = viewModel(ArticleRoute(articleId = story.id))
    assertEquals(0, repository.relatedRequests)

    vm.loadRelated()
    vm.loadRelated()

    assertEquals(1, repository.relatedRequests)
    // The article itself is left out, and the rest cut to five.
    assertEquals((1..5).map { "related-$it" }, vm.related.value.map { it.articleId })
  }

  @Test
  fun failedRelatedStoriesLeaveTheArticleOnScreen() = runTest {
    repository.result = Outcome.Success(story)
    repository.related = Outcome.Failure(DomainError.Network)
    val vm = viewModel(ArticleRoute(articleId = story.id))

    vm.loadRelated()

    assertEquals(emptyList(), vm.related.value)
    assertTrue(vm.state.value is ViewState.Success)
  }

  private val story = Article(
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
}
