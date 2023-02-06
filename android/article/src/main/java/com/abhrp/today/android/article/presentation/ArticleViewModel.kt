package com.abhrp.today.android.article.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@HiltViewModel
class ArticleViewModel @Inject constructor(
  private val getArticleInteractor: GetArticleInteractor,
  private val getNewsItemFromCacheInteractor: GetNewsItemFromCacheInteractor,
  private val articleViewMapper: ArticleViewMapper,
) : ViewModel() {
  private val _articleFlow = MutableStateFlow<ViewState<ArticleView>>(ViewState.Empty())
  val articleFlow: StateFlow<ViewState<ArticleView>> = _articleFlow
  fun fetchArticle(itemId: String) {
    viewModelScope.launch {
      _articleFlow.emit(ViewState.Loading())
      if (itemId.isBlank()) {
        _articleFlow.emit(ViewState.Error("id cannot be null"))
      } else {
        val id = getNewsItemFromCacheInteractor.getNewsItem(itemId).id
        val response = getArticleInteractor.execute(id)
        if (response.error != null) {
          _articleFlow.emit(ViewState.Error(response.error))
        } else {
          val viewState = articleViewMapper.map(response)
          _articleFlow.emit(viewState)
        }
      }
    }
  }

  fun fetch(itemId: String): Flow<ViewState<ArticleView>> = flow {
    emit(ViewState.Loading())
    if (itemId.isBlank()) {
      emit(ViewState.Error("id cannot be null"))
    } else {
      val id = getNewsItemFromCacheInteractor.getNewsItem(itemId).id
      val response = getArticleInteractor.execute(id)
      if (response.error != null) {
        emit(ViewState.Error(response.error))
      } else {
        val viewState = articleViewMapper.map(response)
        emit(viewState)
      }
    }
  }
}
