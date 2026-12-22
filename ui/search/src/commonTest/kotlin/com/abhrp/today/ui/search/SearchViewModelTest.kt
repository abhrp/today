package com.abhrp.today.ui.search

import androidx.lifecycle.SavedStateHandle
import com.abhrp.today.domain.model.FeedPage
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.model.StoryOrder
import com.abhrp.today.domain.repository.SearchRepository
import com.abhrp.today.domain.repository.SectionRepository
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.AddRecentSearchUseCase
import com.abhrp.today.domain.usecase.ClearRecentSearchesUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.ObserveRecentSearchesUseCase
import com.abhrp.today.domain.usecase.SearchNewsUseCase
import com.abhrp.today.ui.search.presentation.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
  private val added = mutableListOf<String>()
  private var historyFails = false

  private val repository = object : SearchRepository {
    override suspend fun search(request: SearchRequest, pageNo: Int) = Outcome.Success(FeedPage(pageNo, emptyList()))
    override fun observeRecentSearches() = flowOf(emptyList<String>())
    override suspend fun addRecentSearch(text: String, searchedAt: Instant) {
      check(!historyFails) { "disk full" }
      added += text
    }
    override suspend fun clearRecentSearches() = Unit
  }

  private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) = SearchViewModel(
    savedState,
    SearchNewsUseCase(repository),
    ObserveRecentSearchesUseCase(repository),
    AddRecentSearchUseCase(repository),
    ClearRecentSearchesUseCase(repository),
    GetSectionsUseCase(FakeSections),
  )

  @BeforeTest
  fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @AfterTest
  fun tearDown() = Dispatchers.resetMain()

  @Test
  fun searchIsTrimmedAndRemembered() {
    val viewModel = viewModel()

    assertTrue(viewModel.search(" climate "))

    assertEquals(SearchRequest("climate"), viewModel.results.value?.request)
    assertEquals(listOf("climate"), added)
  }

  @Test
  fun tooShortSearchChangesNothing() {
    val viewModel = viewModel()

    assertFalse(viewModel.search(" ab "))

    assertNull(viewModel.results.value)
    assertEquals(emptyList(), added)
  }

  @Test
  fun searchComesBackAfterProcessDeath() {
    val savedState = SavedStateHandle()
    viewModel(savedState).run {
      search("climate")
      setOrder(StoryOrder.OLDEST)
      setSection("science")
    }

    assertEquals(
      SearchRequest("climate", StoryOrder.OLDEST, "science"),
      viewModel(savedState).results.value?.request,
    )
  }

  @Test
  fun failingHistoryDoesNotStopTheSearch() {
    historyFails = true
    val viewModel = viewModel()

    viewModel.search("climate")

    assertEquals("climate", viewModel.results.value?.request?.text)
  }
}

/** One section, so tests can filter by it. */
internal object FakeSections : SectionRepository {
  override suspend fun getSections() = Outcome.Success(listOf(Section("science", "Science")))
}
