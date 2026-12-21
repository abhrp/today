package com.abhrp.today.android.article.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.article.mapper.toArticleView
import com.abhrp.today.android.core.navigation.ArticleRoute
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * [route] comes from the back stack entry's SavedStateHandle (see articleModule), so the
 * arguments survive process death.
 */
class ArticleViewModel(
  private val route: ArticleRoute,
  private val getArticle: GetArticleUseCase,
  private val getFeedItem: GetFeedItemUseCase,
  private val observeArticleSaved: ObserveArticleSavedUseCase,
  private val saveArticle: SaveArticleUseCase,
  private val removeSavedArticle: RemoveSavedArticleUseCase,
) : ViewModel() {
  private val _state = MutableStateFlow<ViewState<ArticleView>>(ViewState.Loading)

  /** Survives configuration changes, so rotating the screen does not fetch the article again. */
  val state: StateFlow<ViewState<ArticleView>> = _state.asStateFlow()

  private var loadJob: Job? = null

  /**
   * Id of the article on screen, set once it has loaded. Saving needs it, and a loaded article
   * is also cached, which is what lets the saved copy open offline.
   */
  private val loadedArticleId = MutableStateFlow<String?>(null)

  /** Whether the article on screen is saved; false until it has loaded. */
  @OptIn(ExperimentalCoroutinesApi::class)
  val isSaved: StateFlow<Boolean> = loadedArticleId
    .flatMapLatest { id -> if (id == null) flowOf(false) else observeArticleSaved(id) }
    .catch { e ->
      AppLogger.e("Failed to read saved state", e)
      emit(false)
    }
    // Eagerly, so toggleSaved always reads the current state.
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  init {
    load()
  }

  fun retry() = load()

  fun toggleSaved() {
    val id = loadedArticleId.value ?: return
    val save = !isSaved.value
    viewModelScope.launch {
      try {
        if (save) saveArticle(id) else removeSavedArticle(id)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // The icon keeps showing the stored state, so a failed write is visible as no change.
        AppLogger.e("Failed to update saved article", e)
      }
    }
  }

  private fun load() {
    loadJob?.cancel()
    loadJob = viewModelScope.launch {
      fetchArticle(route.itemId, route.articleId).collect { _state.value = it }
    }
  }

  internal fun fetchArticle(itemId: String? = null, articleId: String? = null): Flow<ViewState<ArticleView>> = flow {
    emit(ViewState.Loading)
    val id = resolveArticleId(itemId, articleId)
    if (id == null) {
      emit(ViewState.Error(DomainError.NotFound))
      return@flow
    }
    when (val result = getArticle(id)) {
      is Outcome.Failure -> emit(ViewState.Error(result.error))
      is Outcome.Success -> {
        loadedArticleId.value = result.value.id
        emit(ViewState.Success(result.value.toArticleView()))
      }
    }
  }.catch { e ->
    AppLogger.e("Failed to load article", e)
    emit(ViewState.Error(DomainError.Unknown))
  }

  /**
   * Prefers an explicit article id. Otherwise looks up the feed item, which may be gone if the
   * feed was refreshed or the process was recreated while this screen was on the back stack.
   */
  private suspend fun resolveArticleId(itemId: String?, articleId: String?): String? {
    if (!articleId.isNullOrBlank()) return articleId
    if (itemId.isNullOrBlank()) return null
    return getFeedItem(itemId)?.articleId
  }
}
