package com.abhrp.today.ui.search

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.model.StoryOrder
import com.abhrp.today.domain.repository.SearchRepository
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.AddRecentSearchUseCase
import com.abhrp.today.domain.usecase.ClearRecentSearchesUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.ObserveRecentSearchesUseCase
import com.abhrp.today.domain.usecase.SearchNewsUseCase
import com.abhrp.today.ui.core.theme.NewsAppTheme
import com.abhrp.today.ui.search.presentation.SearchViewModel
import com.abhrp.today.ui.search.ui.SearchScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalTestApi::class)
class SearchScreenTest {
  private class FakeSearch : SearchRepository {
    val requests = mutableListOf<SearchRequest>()
    val recent = MutableStateFlow(emptyList<String>())

    override suspend fun search(request: SearchRequest, pageNo: Int): Outcome<FeedPage> {
      requests += request
      val stories = if (request.text == "nothing") emptyList() else listOf(story("${request.text} ${request.order}"))
      return Outcome.Success(FeedPage(pageNo, stories, totalPages = 1))
    }

    override fun observeRecentSearches() = recent
    override suspend fun addRecentSearch(text: String, searchedAt: Instant) = recent.update { listOf(text) + it }
    override suspend fun clearRecentSearches() = recent.update { emptyList() }

    private fun story(title: String) = NewsItem(title, title, "article", title, "", Clock.System.now(), "", "World")
  }

  private val repository = FakeSearch()

  private fun ComposeUiTest.showSearch() {
    val viewModel = SearchViewModel(
      SavedStateHandle(),
      SearchNewsUseCase(repository),
      ObserveRecentSearchesUseCase(repository),
      AddRecentSearchUseCase(repository),
      ClearRecentSearchesUseCase(repository),
      GetSectionsUseCase(FakeSections),
    )
    setContent { NewsAppTheme { SearchScreen(rememberNavController(), viewModel) } }
  }

  private fun ComposeUiTest.waitForText(text: String) = waitUntil(timeoutMillis = 5_000) {
    runCatching { onNodeWithText(text).assertExists() }.isSuccess
  }

  private fun ComposeUiTest.type(text: String) = onNodeWithTag("search.field").performTextInput(text)

  private fun ComposeUiTest.submit() = onNodeWithTag("search.field").performImeAction()

  @Test
  fun searchesOnlyWhenSubmittedAndAgainForAnotherOrder() = runComposeUiTest {
    showSearch()
    type("  climate ")
    waitForIdle()
    assertEquals(emptyList(), repository.requests)

    submit()
    waitForText("climate RELEVANCE")
    onNodeWithText("Newest").performClick()
    waitForText("climate NEWEST")

    val climate = SearchRequest("climate")
    assertEquals(listOf(climate, climate.copy(order = StoryOrder.NEWEST)), repository.requests)
  }

  @Test
  fun tooShortTextIsExplainedAndNotSent() = runComposeUiTest {
    showSearch()
    type("ab")
    submit()

    waitForText("Type at least 3 characters")
    assertEquals(emptyList(), repository.requests)
  }

  @Test
  fun noMatchesAreReported() = runComposeUiTest {
    showSearch()
    type("nothing")
    submit()

    waitForText("No stories found for “nothing”")
  }

  @Test
  fun clearingTheFieldOffersTheRecentSearchToRunAgain() = runComposeUiTest {
    showSearch()
    type("football")
    submit()
    waitForText("football RELEVANCE")

    onNodeWithContentDescription("Clear search").performClick()
    waitForText("Recent searches")
    onNodeWithText("football").performClick()

    waitForText("football RELEVANCE")
    assertEquals(2, repository.requests.size)
  }
}
