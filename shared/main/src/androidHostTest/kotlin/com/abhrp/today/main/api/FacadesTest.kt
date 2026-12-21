package com.abhrp.today.main.api

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.repository.ArticleRepository
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.repository.SavedArticleRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class FacadesTest {
  private val published = Instant.parse("2026-12-21T10:00:00Z")

  private fun article(id: String) = Article(
    id = id,
    type = "article",
    title = "Title $id",
    byline = "A Reporter",
    body = "<p>body</p>",
    bodyText = "body",
    publishedAt = published,
    lastModified = Instant.parse("2026-12-21T11:00:00Z"),
    imageUrl = "https://example.com/$id.jpg",
    publication = "The Guardian",
    sectionName = "World",
    sectionId = "world",
  )

  private val item = NewsItem(
    itemId = "item-1",
    articleId = "world/2026/dec/21/story",
    type = "article",
    title = "Headline",
    url = "https://www.theguardian.com/world/2026/dec/21/story",
    publishedAt = published,
    imageUrl = "https://example.com/1.jpg",
    sectionName = "World",
  )

  private class FakeNews(var result: () -> Outcome<FeedPage>) : NewsRepository {
    override suspend fun getFeed(query: FeedQuery): Outcome<FeedPage> = result()
  }

  private inner class FakeArticles(var result: Outcome<Article>) : ArticleRepository {
    val requested = mutableListOf<String>()
    override suspend fun getArticle(id: String): Outcome<Article> {
      requested += id
      return result
    }
    override suspend fun getFeedItem(itemId: String): NewsItem? = item.takeIf { it.itemId == itemId }
  }

  private inner class FakeSaved : SavedArticleRepository {
    val saved = MutableStateFlow(emptyMap<String, Instant>())
    override suspend fun saveArticle(articleId: String, savedAt: Instant) {
      if (articleId !in saved.value) saved.value += articleId to savedAt
    }
    override suspend fun removeArticle(articleId: String) {
      saved.value -= articleId
    }
    override fun observeSavedArticles(): Flow<List<SavedArticle>> = saved.map { map ->
      map.entries.sortedByDescending { it.value }.map { SavedArticle(article(it.key), it.value) }
    }
    override fun observeIsSaved(articleId: String): Flow<Boolean> = saved.map { articleId in it }
  }

  private fun feed(result: () -> Outcome<FeedPage>) = FeedSource(GetNewsUseCase(FakeNews(result)))

  private fun reader(repository: FakeArticles) =
    ArticleReader(GetArticleUseCase(repository), GetFeedItemUseCase(repository))

  private fun TestScope.saved(repository: FakeSaved) = SavedArticles(
    ObserveSavedArticlesUseCase(repository),
    ObserveArticleSavedUseCase(repository),
    SaveArticleUseCase(repository),
    RemoveSavedArticleUseCase(repository),
    UnconfinedTestDispatcher(testScheduler),
  )

  @Test
  fun feedPageIsMappedToPlainTypes() = runTest {
    val page = feed { Outcome.Success(FeedPage(pageNo = 2, items = listOf(item))) }.page(2)

    assertEquals(2, page.pageNo)
    assertEquals(
      Headline("item-1", "world/2026/dec/21/story", "Headline", "World", "https://example.com/1.jpg", published.toEpochMilliseconds()),
      page.headlines.single(),
    )
  }

  @Test
  fun feedFailureIsThrownAsTypedError() = runTest {
    val error = assertFailsWith<AppError> { feed { Outcome.Failure(DomainError.Http(503)) }.page(1) }
    assertEquals(ErrorKind.HTTP, error.kind)
    assertEquals(503, error.httpCode)
  }

  @Test
  fun unexpectedExceptionBecomesUnknownInsteadOfCrashingSwift() = runTest {
    val error = assertFailsWith<AppError> { feed { throw IllegalStateException("boom") }.page(1) }
    assertEquals(ErrorKind.UNKNOWN, error.kind)
  }

  @Test
  fun articleIsLoadedByArticleIdOrThroughTheFeedItem() = runTest {
    val repository = FakeArticles(Outcome.Success(article("world/2026/dec/21/story")))

    val byId = reader(repository).article(itemId = null, articleId = "world/2026/dec/21/story")
    val byItem = reader(repository).article(itemId = "item-1", articleId = null)

    assertEquals(listOf("world/2026/dec/21/story", "world/2026/dec/21/story"), repository.requested)
    assertEquals("<p>body</p>", byId.bodyHtml)
    assertEquals("A Reporter", byItem.byline)
    assertTrue(byId.publishedDisplay.isNotBlank())
  }

  @Test
  fun articleWithNoResolvableIdIsNotFound() = runTest {
    val repository = FakeArticles(Outcome.Success(article("x")))

    val error = assertFailsWith<AppError> { reader(repository).article(itemId = "evicted", articleId = null) }

    assertEquals(ErrorKind.NOT_FOUND, error.kind)
    assertTrue(repository.requested.isEmpty())
  }

  @Test
  fun savedWatchFollowsChangesUntilCancelled() = runTest {
    val repository = FakeSaved()
    val facade = saved(repository)
    val seen = mutableListOf<List<String>>()

    val watch = facade.watchAll { list -> seen += list.map { it.articleId } }
    facade.save("a")
    watch.cancel()
    facade.save("b")

    assertEquals(listOf(emptyList(), listOf("a")), seen)
  }

  @Test
  fun restoreKeepsTheOriginalSaveTime() = runTest {
    val repository = FakeSaved()
    val facade = saved(repository)
    repository.saveArticle("a", Instant.parse("2026-12-01T08:00:00Z"))
    val removed = mutableListOf<SavedHeadline>()
    facade.watchAll { removed.clear(); removed += it }.cancel()

    facade.remove("a")
    facade.restore(removed.single())

    assertEquals(Instant.parse("2026-12-01T08:00:00Z"), repository.saved.value["a"])
  }

  @Test
  fun isSavedWatchReportsEachChange() = runTest {
    val facade = saved(FakeSaved())
    val states = mutableListOf<Boolean>()

    facade.watchIsSaved("a") { states += it }
    facade.save("a")
    facade.remove("a")

    assertEquals(listOf(false, true, false), states)
  }

  @Test
  fun linksUseTheSharedPolicy() {
    val links = Links()
    assertEquals(LinkDestination(LinkKind.ARTICLE, "world/2026/dec/21/story"), links.destination("https://www.theguardian.com/world/2026/dec/21/story"))
    assertEquals(LinkKind.IN_APP_BROWSER, links.destination("https://amp.theguardian.com/x").kind)
    assertEquals(LinkKind.EXTERNAL, links.destination("mailto:a@b.c").kind)
  }
}
