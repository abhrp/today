package com.abhrp.today.ui.saved.presentation

import com.abhrp.today.ui.core.resource.ViewState
import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModelTest {
  /** Bookmarks in memory, listed newest save first like the SQLDelight query. */
  private class FakeSavedRepository(articles: List<Article>) : SavedArticleRepository {
    private val byId = articles.associateBy { it.id }
    val saved = MutableStateFlow(emptyMap<String, Instant>())
    var failWith: Exception? = null

    override suspend fun saveArticle(articleId: String, savedAt: Instant) {
      saved.value += articleId to savedAt
    }

    override suspend fun removeArticle(articleId: String) {
      saved.value -= articleId
    }

    override fun observeSavedArticles(): Flow<List<SavedArticle>> = failWith?.let { e -> flow { throw e } }
      ?: saved.map { map ->
        map.entries.sortedByDescending { it.value }.map { SavedArticle(byId.getValue(it.key), it.value) }
      }

    override fun observeIsSaved(articleId: String): Flow<Boolean> = saved.map { articleId in it }
  }

  @BeforeTest
  fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @AfterTest
  fun resetMain() = Dispatchers.resetMain()

  private val first = article("world/2026/dec/20/first")
  private val second = article("world/2026/dec/21/second")
  private val repository = FakeSavedRepository(listOf(first, second))

  private fun viewModel() = SavedViewModel(
    ObserveSavedArticlesUseCase(repository),
    SaveArticleUseCase(repository),
    RemoveSavedArticleUseCase(repository),
  )

  private fun ids(state: ViewState<List<SavedArticle>>) =
    (state as ViewState.Success).data.map { it.article.id }

  @Test
  fun listFollowsTheStoreNewestSaveFirst() = runTest {
    val vm = viewModel()
    // The state is shared while the screen collects it.
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
    assertEquals(emptyList<String>(), ids(vm.state.value))

    repository.saveArticle(first.id, Instant.parse("2026-12-21T09:00:00Z"))
    repository.saveArticle(second.id, Instant.parse("2026-12-21T10:00:00Z"))

    assertEquals(listOf(second.id, first.id), ids(vm.state.value))
  }

  @Test
  fun undoPutsARemovedArticleBackInItsPlace() = runTest {
    repository.saveArticle(first.id, Instant.parse("2026-12-21T09:00:00Z"))
    repository.saveArticle(second.id, Instant.parse("2026-12-21T10:00:00Z"))
    val vm = viewModel()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
    val removed = (vm.state.value as ViewState.Success).data.last()

    vm.remove(removed)
    assertEquals(listOf(second.id), ids(vm.state.value))

    vm.undoRemove(removed)
    assertEquals(listOf(second.id, first.id), ids(vm.state.value))
    assertEquals(Instant.parse("2026-12-21T09:00:00Z"), repository.saved.value[first.id])
  }

  @Test
  fun storeFailureIsShownAsAnError() = runTest {
    repository.failWith = IllegalStateException("database closed")
    val vm = viewModel()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

    assertEquals(ViewState.Error(DomainError.Unknown), vm.state.value)
  }

  private fun article(id: String) = Article(
    id = id,
    type = "article",
    title = "Title $id",
    body = "<p>body</p>",
    bodyText = "body",
    publishedAt = Instant.parse("2026-12-20T10:00:00Z"),
    lastModified = Instant.parse("2026-12-20T11:00:00Z"),
    publication = "The Guardian",
    sectionName = "World",
    sectionId = "world",
  )
}
