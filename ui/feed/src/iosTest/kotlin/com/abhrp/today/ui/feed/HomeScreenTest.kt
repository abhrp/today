package com.abhrp.today.ui.feed

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.compose.rememberNavController
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.repository.NewsRepository
import com.abhrp.today.domain.repository.SectionRepository
import com.abhrp.today.domain.repository.TopStoriesRepository
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetLocalNewsUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.GetTopStoriesUseCase
import com.abhrp.today.domain.usecase.ObserveEditionUseCase
import com.abhrp.today.domain.usecase.ObserveLocalNewsChoiceUseCase
import com.abhrp.today.domain.usecase.SetLocalNewsChoiceUseCase
import com.abhrp.today.ui.core.theme.NewsAppTheme
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.feed.ui.HomeScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlinx.coroutines.CompletableDeferred

@OptIn(ExperimentalTestApi::class)
class HomeScreenTest {
  private val feedRequests = mutableListOf<String?>()
  private val topStories = CompletableDeferred<Outcome<TopStories>>()

  private val settings = FakeSettings()
  private val finder = FakePlaceFinder()
  private val localNews = FakeLocalNews()

  private fun story(title: String) = NewsItem(title, title, "article", title, "", Clock.System.now(), "", "World")

  private fun ComposeUiTest.showHome() {
    val news = object : NewsRepository {
      override suspend fun getFeed(query: FeedQuery): Outcome<FeedPage> {
        feedRequests += query.sectionId
        return Outcome.Success(FeedPage(1, listOf(story("Story in ${query.sectionId ?: "all"}")), totalPages = 1))
      }
    }
    val sections = object : SectionRepository {
      override suspend fun getSections() = Outcome.Success(listOf(Section("science", "Science")))
    }
    val top = object : TopStoriesRepository {
      override suspend fun getTopStories(edition: Edition) = topStories.await()
    }
    val viewModel = FeedViewModel(
      SavedStateHandle(),
      GetNewsUseCase(news),
      GetSectionsUseCase(sections),
      GetTopStoriesUseCase(top, settings),
      ObserveEditionUseCase(settings),
      GetLocalNewsUseCase(localNews, settings, finder),
      ObserveLocalNewsChoiceUseCase(settings),
      SetLocalNewsChoiceUseCase(settings),
    )
    setContent { NewsAppTheme { HomeScreen(rememberNavController(), viewModel) } }
  }

  private fun ComposeUiTest.waitForText(text: String) = waitUntil(timeoutMillis = 5_000) {
    runCatching { onNodeWithText(text).assertExists() }.isSuccess
  }

  @Test
  fun topStoriesThatArriveLateAreInView() = runComposeUiTest {
    showHome()
    waitForText("Story in all")

    topStories.complete(Outcome.Success(TopStories(listOf(story("A pick")), emptyList())))

    waitForText("A pick")
    onNodeWithText("Editors’ picks").assertIsDisplayed()
  }

  @Test
  fun failedTopStoriesLeaveTheFeedAlone() = runComposeUiTest {
    topStories.complete(Outcome.Failure(DomainError.Network))
    showHome()

    waitForText("Story in all")
    onNodeWithText("Editors’ picks").assertDoesNotExist()
  }

  @Test
  fun sectionShowsItsOwnStoriesAndGoingBackDoesNotLoadAgain() = runComposeUiTest {
    topStories.complete(Outcome.Success(TopStories(listOf(story("A pick")), emptyList())))
    showHome()
    waitForText("A pick")

    onNodeWithText("Science").performClick()
    waitForText("Story in science")
    onNodeWithText("A pick").assertDoesNotExist()
    onNodeWithText("All").performClick()
    waitForText("Story in all")

    assertEquals(listOf(null, "science"), feedRequests)
  }

  @Test
  fun decliningRemovesTheOfferWithoutLookingForThePlace() = runComposeUiTest {
    topStories.complete(Outcome.Failure(DomainError.Network))
    showHome()
    waitForText("News near you")

    onNodeWithText("No thanks").performClick()
    waitForIdle()

    onNodeWithText("News near you").assertDoesNotExist()
    assertEquals(LocalNewsChoice.OFF, settings.choice.value)
    assertEquals(0, finder.lookups)
  }

  @Test
  fun localStoriesNameThePlaceTheyAreAbout() = runComposeUiTest {
    topStories.complete(Outcome.Failure(DomainError.Network))
    settings.choice.value = LocalNewsChoice.ON
    showHome()

    waitForText("News for Germany")
    onNodeWithText("Local story").assertExists()
    onNodeWithText("See all").assertExists()
  }
}
