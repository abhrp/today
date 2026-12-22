package com.abhrp.today.ui.feed

import androidx.lifecycle.SavedStateHandle
import com.abhrp.today.domain.model.Edition
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.FeedQuery
import com.abhrp.today.domain.model.LocalNewsChoice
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
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import com.abhrp.today.ui.feed.presentation.LocalNewsState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
  private val settings = FakeSettings()
  private val finder = FakePlaceFinder()
  private val localNews = FakeLocalNews()

  private val editions = mutableListOf<Edition>()
  private var topStories: Outcome<TopStories> = Outcome.Success(TopStories(emptyList(), emptyList()))

  private fun viewModel(): FeedViewModel {
    val news = object : NewsRepository {
      override suspend fun getFeed(query: FeedQuery) = Outcome.Success(FeedPage(1, emptyList()))
    }
    val sections = object : SectionRepository {
      override suspend fun getSections() = Outcome.Failure(DomainError.Network)
    }
    val top = object : TopStoriesRepository {
      override suspend fun getTopStories(edition: Edition): Outcome<TopStories> {
        editions += edition
        return topStories
      }
    }
    return FeedViewModel(
      SavedStateHandle(),
      GetNewsUseCase(news),
      GetSectionsUseCase(sections),
      GetTopStoriesUseCase(top, settings),
      ObserveEditionUseCase(settings),
      GetLocalNewsUseCase(localNews, settings, finder),
      ObserveLocalNewsChoiceUseCase(settings),
      SetLocalNewsChoiceUseCase(settings),
    )
  }

  @BeforeTest
  fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @AfterTest
  fun tearDown() = Dispatchers.resetMain()

  @Test
  fun changingTheEditionReplacesTheTopStories() {
    val viewModel = viewModel()
    topStories = Outcome.Failure(DomainError.Network)

    settings.edition.value = Edition.US

    assertEquals(listOf(Edition.UK, Edition.US), editions)
    // The other edition's stories are gone even though the new ones did not load.
    assertEquals(null, viewModel.topStories.value)
  }

  @Test
  fun nothingIsLookedUpBeforeTheReaderAgrees() {
    val viewModel = viewModel()

    assertEquals(LocalNewsState.Offered, viewModel.localNews.value)
    viewModel.refresh()
    assertEquals(0, finder.lookups)
  }

  @Test
  fun allowingLocationShowsLocalStories() {
    val viewModel = viewModel()

    viewModel.onLocationAnswer(isAllowed = true)

    assertTrue(viewModel.localNews.value is LocalNewsState.Shown)
  }

  @Test
  fun refusingLocationTurnsLocalNewsOff() {
    val viewModel = viewModel()

    viewModel.onLocationAnswer(isAllowed = false)

    assertEquals(LocalNewsState.Hidden, viewModel.localNews.value)
    assertEquals(LocalNewsChoice.OFF, settings.choice.value)
  }

  @Test
  fun failureIsOnlyMentionedRightAfterTurningItOn() {
    localNews.answer = Outcome.Failure(DomainError.Network)
    val viewModel = viewModel()

    viewModel.onLocationAnswer(isAllowed = true)
    assertEquals(LocalNewsState.Unavailable, viewModel.localNews.value)

    assertEquals(LocalNewsState.Hidden, viewModel().localNews.value)
  }

  @Test
  fun failedRefreshKeepsTheStoriesAndTurningOffRemovesThem() {
    settings.choice.value = LocalNewsChoice.ON
    val viewModel = viewModel()
    val shown = viewModel.localNews.value
    localNews.answer = Outcome.Failure(DomainError.Network)

    viewModel.refresh()
    assertEquals(shown, viewModel.localNews.value)

    settings.choice.value = LocalNewsChoice.OFF
    assertEquals(LocalNewsState.Hidden, viewModel.localNews.value)
  }
}
