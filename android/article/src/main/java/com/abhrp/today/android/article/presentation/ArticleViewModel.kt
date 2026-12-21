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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

/**
 * [route] comes from the back stack entry's SavedStateHandle (see articleModule), so the
 * arguments survive process death.
 */
class ArticleViewModel(
  private val route: ArticleRoute,
  private val getArticle: GetArticleUseCase,
  private val getFeedItem: GetFeedItemUseCase,
) : ViewModel() {
  private val _state = MutableStateFlow<ViewState<ArticleView>>(ViewState.Loading)

  /** Survives configuration changes, so rotating the screen does not fetch the article again. */
  val state: StateFlow<ViewState<ArticleView>> = _state.asStateFlow()

  private var loadJob: Job? = null

  init {
    load()
  }

  fun retry() = load()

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
      is Outcome.Success -> emit(ViewState.Success(result.value.toArticleView()))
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
