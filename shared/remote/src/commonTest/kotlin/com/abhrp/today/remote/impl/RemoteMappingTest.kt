package com.abhrp.today.remote.impl

import com.abhrp.today.domain.model.Article
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.LocalNews
import com.abhrp.today.domain.model.Place
import com.abhrp.today.domain.model.PlaceMatch
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.model.StoryOrder
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.remote.config.NetworkInteractor
import com.abhrp.today.remote.impl.article.ArticleRemoteImpl
import com.abhrp.today.remote.impl.feed.NewsRemoteImpl
import com.abhrp.today.remote.impl.local_news.LocalNewsRemoteImpl
import com.abhrp.today.remote.impl.search.SearchRemoteImpl
import com.abhrp.today.remote.impl.top_stories.TopStoriesRemoteImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

/** The API's JSON field names map onto the domain models, and queries go out in its format. */
class RemoteMappingTest {
  private val requests = mutableListOf<HttpRequestData>()

  private fun interactor(body: String) = NetworkInteractor(
    HttpClient(
      MockEngine { request ->
        requests += request
        respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
      }
    ) {
      install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
  )

  @Test
  fun feedPageMapsApiFieldsAndSendsIsoDates() = runTest {
    val body = """
      {"total":1,"pages":1,"pageSize":20,"currentPage":2,"items":[{
        "itemId":"item-1","id":"world/2026/dec/21/story","type":"article","title":"Title",
        "url":"https://example.com/story","publicationDate":"2026-12-21T10:00:00Z",
        "imageUrl":"https://example.com/i.jpg","sectionName":"World"}]}
    """.trimIndent()
    val query = FeedQuery(pageNo = 2, from = LocalDate(2026, 12, 16), to = LocalDate(2026, 12, 21))

    val page = assertIs<Outcome.Success<FeedPage>>(NewsRemoteImpl(interactor(body)).getFeed(query)).value

    assertEquals(2, page.pageNo)
    val item = page.items.single()
    assertEquals("world/2026/dec/21/story", item.articleId)
    assertEquals(Instant.parse("2026-12-21T10:00:00Z"), item.publishedAt)
    val params = requests.single().url.parameters
    assertEquals("2026-12-16", params["fromDate"])
    assertEquals("2026-12-21", params["toDate"])
    assertEquals("2", params["pageNo"])
  }

  @Test
  fun searchSendsTheRequestAndReadsThePageCount() = runTest {
    val body = """{"total":41,"pages":3,"pageSize":20,"currentPage":2,"items":[]}"""
    val request = SearchRequest("climate change", StoryOrder.NEWEST, sectionId = "science")

    val result = SearchRemoteImpl(interactor(body)).search(request, pageNo = 2)

    assertEquals(3, assertIs<Outcome.Success<FeedPage>>(result).value.totalPages)
    val url = requests.single().url
    assertEquals("search", url.rawSegments.last())
    val sent = listOf("q", "orderBy", "section", "pageNo").map { url.parameters[it] }
    assertEquals(listOf<String?>("climate change", "newest", "science", "2"), sent)
  }

  @Test
  fun topStoriesAreReadPerEditionWithoutRepeats() = runTest {
    fun story(itemId: String, id: String) = """{"itemId":"$itemId","id":"$id","type":"article","title":"T",
      "url":"","publicationDate":"2026-12-21T10:00:00Z","imageUrl":"","sectionName":"World"}"""
    val body = """{"editorsPicks":[${story("1", "a")},${story("2", "a")}],"mostViewed":[${story("3", "b")}]}"""

    val result = TopStoriesRemoteImpl(interactor(body)).getTopStories(Edition.US)

    val top = assertIs<Outcome.Success<TopStories>>(result).value
    assertEquals(listOf("a"), top.editorsPicks.map { it.articleId })
    assertEquals(listOf("b"), top.mostViewed.map { it.articleId })
    assertEquals("us", requests.single().url.parameters["edition"])
  }

  @Test
  fun relatedStoriesKeepTheSlashesOfTheArticleId() = runTest {
    val result = ArticleRemoteImpl(interactor("""{"items":[]}""")).getRelatedStories("world/2026/dec/21/story")

    assertEquals(Outcome.Success(emptyList()), result)
    assertEquals("/related/world/2026/dec/21/story", requests.single().url.encodedPath)
  }

  @Test
  fun localNewsSaysWhichPlaceItIsAbout() = runTest {
    val body = """{"location":{"name":"Germany","matchedBy":"country"},"total":9,"pages":2,"pageSize":5,
      "currentPage":1,"items":[]}"""

    val result = LocalNewsRemoteImpl(interactor(body)).getLocalNews(Place("Berlin", "DE"), pageNo = 1, pageSize = 5)

    val expected = LocalNews("Germany", PlaceMatch.COUNTRY, FeedPage(1, emptyList(), totalPages = 2))
    assertEquals(Outcome.Success(expected), result)
    val url = requests.single().url
    assertEquals("/news/location", url.encodedPath)
    assertEquals(listOf<String?>("Berlin", "DE", "5"), listOf("city", "country", "pageSize").map { url.parameters[it] })
  }

  @Test
  fun unknownPartsOfThePlaceAreNotSent() = runTest {
    val body = """{"location":{"name":"DE","matchedBy":"new way"},"pages":1,"currentPage":1,"items":[]}"""

    val result = LocalNewsRemoteImpl(interactor(body)).getLocalNews(Place(null, "DE"), pageNo = 1, pageSize = 5)

    assertEquals(PlaceMatch.MENTION, assertIs<Outcome.Success<LocalNews>>(result).value.match)
    assertEquals(false, "city" in requests.single().url.parameters)
  }

  @Test
  fun articleMapsHeadlineAndOptionalFields() = runTest {
    val body = """
      {"id":"world/2026/dec/21/story","type":"article","headline":"Headline","body":"<p>b</p>",
       "bodyText":"b","publicationDate":"2026-12-21T10:00:00Z","lastModified":"2026-12-21T11:00:00Z",
       "publication":"The Guardian","sectionName":"World","sectionId":"world"}
    """.trimIndent()

    val result = ArticleRemoteImpl(interactor(body)).getArticle("world/2026/dec/21/story")
    val article = assertIs<Outcome.Success<Article>>(result).value

    assertEquals("Headline", article.title)
    assertEquals("", article.subtitle)
    assertEquals("", article.imageUrl)
  }
}
