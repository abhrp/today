package com.abhrp.today.ui.feed.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.LocalNewsChoice
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.domain.model.Section
import com.abhrp.today.domain.model.TopStories
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetLocalNewsUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.GetSectionsUseCase
import com.abhrp.today.domain.usecase.GetTopStoriesUseCase
import com.abhrp.today.domain.usecase.ObserveEditionUseCase
import com.abhrp.today.domain.usecase.ObserveLocalNewsChoiceUseCase
import com.abhrp.today.domain.usecase.SetLocalNewsChoiceUseCase
import com.abhrp.today.ui.stories.pagedStories
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The stories of one section, or of all when [sectionId] is null. */
internal class Feed(val sectionId: String?, val stories: Flow<PagingData<NewsItem>>)

internal class FeedViewModel(
  private val savedState: SavedStateHandle,
  private val getNews: GetNewsUseCase,
  private val getSections: GetSectionsUseCase,
  private val getTopStories: GetTopStoriesUseCase,
  observeEdition: ObserveEditionUseCase,
  private val getLocalNews: GetLocalNewsUseCase,
  observeLocalNewsChoice: ObserveLocalNewsChoiceUseCase,
  private val setLocalNewsChoice: SetLocalNewsChoiceUseCase,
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

  private val _localNews = MutableStateFlow<LocalNewsState>(LocalNewsState.Hidden)
  val localNews: StateFlow<LocalNewsState> = _localNews.asStateFlow()

  private var localNewsJob: Job? = null

  /** The reader has turned local news on here and is waiting for it. */
  private var justTurnedOn = false

  init {
    loadSections()
    // Settings can change both while this screen is in the background.
    observeEdition()
      .onEach {
        _topStories.value = null // Never show another edition's.
        loadTopStories()
      }
      .catch { e -> AppLogger.e("Failed to read the edition", e) }
      .launchIn(viewModelScope)
    observeLocalNewsChoice()
      .onEach(::onLocalNewsChoice)
      .catch { e -> AppLogger.e("Failed to read the local news setting", e) }
      .launchIn(viewModelScope)
  }

  fun selectSection(id: String?) {
    savedState[SECTION] = id ?: ALL
  }

  /** The answer to the location prompt, which follows the reader asking for local news. */
  fun onLocationAnswer(isAllowed: Boolean) {
    justTurnedOn = isAllowed
    chooseLocalNews(if (isAllowed) LocalNewsChoice.ON else LocalNewsChoice.OFF)
  }

  fun declineLocalNews() = chooseLocalNews(LocalNewsChoice.OFF)

  /** Refreshes what is shown around the story list, which refreshes itself. */
  fun refresh() {
    if (feed.value.sectionId == null) {
      loadTopStories()
      if (localNewsIsOn) loadLocalNews()
    }
    if (_sections.value.isEmpty()) loadSections()
  }

  private fun feedOf(sectionId: String?) = feeds.getOrPut(sectionId) {
    Feed(sectionId, pagedStories { pageNo -> getNews(pageNo, sectionId) }.cachedIn(viewModelScope))
  }

  private var localNewsIsOn = false

  private fun onLocalNewsChoice(choice: LocalNewsChoice) {
    localNewsIsOn = choice == LocalNewsChoice.ON
    localNewsJob?.cancel()
    when (choice) {
      LocalNewsChoice.UNDECIDED -> _localNews.value = LocalNewsState.Offered
      LocalNewsChoice.OFF -> _localNews.value = LocalNewsState.Hidden
      LocalNewsChoice.ON -> {
        _localNews.value = if (justTurnedOn) LocalNewsState.Loading else LocalNewsState.Hidden
        loadLocalNews()
      }
    }
  }

  private fun loadLocalNews() {
    localNewsJob?.cancel()
    localNewsJob = viewModelScope.launch {
      val news = try {
        (getLocalNews(pageNo = 1, pageSize = LOCAL_STORIES) as? Outcome.Success)?.value
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        AppLogger.e("Failed to load local news", e)
        null
      }
      val current = _localNews.value
      _localNews.value = when {
        news != null && news.page.items.isNotEmpty() -> LocalNewsState.Shown(news)
        // Nothing new, for example offline: keep what is there.
        current is LocalNewsState.Shown -> current
        justTurnedOn -> LocalNewsState.Unavailable
        else -> LocalNewsState.Hidden
      }
      justTurnedOn = false
    }
  }

  private fun chooseLocalNews(choice: LocalNewsChoice) {
    viewModelScope.launch {
      try {
        setLocalNewsChoice(choice)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // The card stays, so the reader can try again.
        AppLogger.e("Failed to store the local news setting", e)
      }
    }
  }

  private fun loadSections() {
    load(_sections) { getSections() }
  }

  private var topStoriesJob: Job? = null

  private fun loadTopStories() {
    topStoriesJob?.cancel()
    topStoriesJob = load(_topStories) { getTopStories() }
  }

  /** Puts what [fetch] returns in [target]. After a failure [target] keeps what it has. */
  private fun <T : R, R> load(target: MutableStateFlow<R>, fetch: suspend () -> Outcome<T>): Job =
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

  private companion object {
    const val SECTION = "section"
    const val ALL = ""
    const val LOCAL_STORIES = 5
  }
}
