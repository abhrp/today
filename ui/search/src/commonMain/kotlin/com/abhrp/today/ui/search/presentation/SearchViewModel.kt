package com.abhrp.today.ui.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.SearchRequest
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.model.StoryOrder
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.AddRecentSearchUseCase
import com.abhrp.today.domain.usecase.ClearRecentSearchesUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.ObserveRecentSearchesUseCase
import com.abhrp.today.domain.usecase.SearchNewsUseCase
import com.abhrp.today.ui.stories.pagedStories
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One search and its pages. A new search is a new object, with a list that starts at the top. */
internal class SearchResults(val request: SearchRequest, val stories: Flow<PagingData<NewsItem>>)

/**
 * Searches only when told to, never while the reader types: the API allows a limited number of
 * requests a day. The search is kept in [savedState], so it survives process death.
 */
internal class SearchViewModel(
  private val savedState: SavedStateHandle,
  private val searchNews: SearchNewsUseCase,
  observeRecentSearches: ObserveRecentSearchesUseCase,
  private val addRecentSearch: AddRecentSearchUseCase,
  private val clearRecentSearches: ClearRecentSearchesUseCase,
  private val getSections: GetSectionsUseCase,
) : ViewModel() {
  /** Null until the reader has searched. */
  val results: StateFlow<SearchResults?> = combine(
    savedState.getStateFlow(TEXT, ""),
    savedState.getStateFlow(ORDER, StoryOrder.RELEVANCE.name),
    savedState.getStateFlow(SECTION, ALL_SECTIONS),
  ) { text, order, section -> SearchRequest.of(text, StoryOrder.valueOf(order), section.ifEmpty { null }) }
    .map { request -> request?.let(::resultsOf) }
    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  val recentSearches: StateFlow<List<String>> = observeRecentSearches()
    .catch { e ->
      AppLogger.e("Failed to read recent searches", e)
      emit(emptyList())
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _sections = MutableStateFlow(emptyList<Section>())

  /** Empty until the first search has been made and they have loaded. */
  val sections: StateFlow<List<Section>> = _sections.asStateFlow()

  init {
    viewModelScope.launch {
      results.first { it != null }
      try {
        val result = getSections()
        if (result is Outcome.Success) _sections.value = result.value
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        AppLogger.e("Failed to load sections", e)
      }
    }
  }

  /** False when [text] is too short to search for. */
  fun search(text: String): Boolean {
    val request = SearchRequest.of(text) ?: return false
    savedState[TEXT] = request.text
    updateRecentSearches { addRecentSearch(request.text) }
    return true
  }

  fun setOrder(order: StoryOrder) {
    savedState[ORDER] = order.name
  }

  fun setSection(id: String?) {
    savedState[SECTION] = id ?: ALL_SECTIONS
  }

  /** Back to the recent searches. */
  fun reset() {
    savedState[TEXT] = ""
    savedState[SECTION] = ALL_SECTIONS
  }

  fun clearRecent() = updateRecentSearches { clearRecentSearches() }

  private fun resultsOf(request: SearchRequest) =
    SearchResults(request, pagedStories { pageNo -> searchNews(request, pageNo) }.cachedIn(viewModelScope))

  private fun updateRecentSearches(update: suspend () -> Unit) {
    viewModelScope.launch {
      try {
        update()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // Only the history is affected; the search itself goes on.
        AppLogger.e("Failed to update recent searches", e)
      }
    }
  }

  private companion object {
    const val TEXT = "text"
    const val ORDER = "order"
    const val SECTION = "section"
    const val ALL_SECTIONS = ""
  }
}
