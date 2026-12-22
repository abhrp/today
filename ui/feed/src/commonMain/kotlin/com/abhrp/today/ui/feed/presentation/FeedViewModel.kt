package com.abhrp.today.ui.feed.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.GetTopStoriesUseCase
import com.abhrp.today.ui.stories.pagedStories
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The stories of one section, or of all when [sectionId] is null. */
internal class Feed(val sectionId: String?, val stories: Flow<PagingData<NewsItem>>)

internal class FeedViewModel(
  private val savedState: SavedStateHandle,
  private val getNews: GetNewsUseCase,
  private val getSections: GetSectionsUseCase,
  private val getTopStories: GetTopStoriesUseCase,
) : ViewModel() {
  /** A feed already opened is kept, so going back to it neither loads again nor loses its place. */
  private val feeds = mutableMapOf<String?, Feed>()

  val feed: StateFlow<Feed> = savedState.getStateFlow(SECTION, ALL)
    .map { feedOf(it.ifEmpty { null }) }
    .stateIn(viewModelScope, SharingStarted.Eagerly, feedOf(savedState.get<String>(SECTION)?.ifEmpty { null }))

  private val _sections = MutableStateFlow(emptyList<Section>())

  /** Empty until loaded; the feed can be read without them. */
  val sections: StateFlow<List<Section>> = _sections.asStateFlow()

  private val _topStories = MutableStateFlow<TopStories?>(null)

  /** Null until loaded, or when they never could be; the feed can be read without them. */
  val topStories: StateFlow<TopStories?> = _topStories.asStateFlow()

  init {
    loadSections()
    loadTopStories()
  }

  fun selectSection(id: String?) {
    savedState[SECTION] = id ?: ALL
  }

  /** Refreshes what is shown around the story list, which refreshes itself. */
  fun refresh() {
    if (feed.value.sectionId == null) loadTopStories()
    if (_sections.value.isEmpty()) loadSections()
  }

  private fun feedOf(sectionId: String?) = feeds.getOrPut(sectionId) {
    Feed(sectionId, pagedStories { pageNo -> getNews(pageNo, sectionId) }.cachedIn(viewModelScope))
  }

  private fun loadSections() = load(_sections) { getSections() }

  private fun loadTopStories() = load(_topStories) { getTopStories() }

  /** Puts what [fetch] returns in [target]. After a failure [target] keeps what it has. */
  private fun <T : R, R> load(target: MutableStateFlow<R>, fetch: suspend () -> Outcome<T>) {
    viewModelScope.launch {
      try {
        val result = fetch()
        if (result is Outcome.Success) target.value = result.value
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        AppLogger.e("Failed to load part of the home screen", e)
      }
    }
  }

  private companion object {
    const val SECTION = "section"
    const val ALL = ""
  }
}
