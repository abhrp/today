package com.abhrp.today.android.article.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.navigation.NavParams
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@HiltViewModel
class ArticleViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val getArticleInteractor: GetArticleInteractor,
  private val getNewsItemFromCacheInteractor: GetNewsItemFromCacheInteractor,
  private val articleViewMapper: ArticleViewMapper,
) : ViewModel() {
  // Navigation arguments; SavedStateHandle keeps them across process death.
  private val itemId: String? = savedStateHandle[NavParams.ITEM_ID]
  private val articleId: String? = savedStateHandle[NavParams.ARTICLE_ID]

  private val _state = MutableStateFlow<ViewState<ArticleView>>(ViewState.Loading())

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
      fetchArticle(itemId, articleId).collect { _state.value = it }
    }
  }

  internal fun fetchArticle(itemId: String? = null, articleId: String? = null): Flow<ViewState<ArticleView>> = flow {
    emit(ViewState.Loading())
    val id = resolveArticleId(itemId, articleId)
    if (id == null) {
      emit(ViewState.Error(ARTICLE_UNAVAILABLE))
      return@flow
    }
    when (val response = getArticleInteractor.execute(id)) {
      is ResultState.Error -> emit(ViewState.Error(response.error))
      is ResultState.Success -> emit(articleViewMapper.map(response))
    }
  }.catch { e ->
    AppLogger.e("Failed to load article", e)
    emit(ViewState.Error(e.message))
  }

  /**
   * Prefers an explicit article id. Otherwise looks up the feed item, which may be gone if the
   * feed was refreshed or the process was recreated while this screen was on the back stack.
   */
  private suspend fun resolveArticleId(itemId: String?, articleId: String?): String? {
    if (!articleId.isNullOrBlank()) return articleId
    if (itemId.isNullOrBlank()) return null
    return getNewsItemFromCacheInteractor.getNewsItem(itemId)?.id
  }

  private companion object {
    const val ARTICLE_UNAVAILABLE = "This article is no longer available. Go back and refresh the feed."
  }
}
