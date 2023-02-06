package com.abhrp.today.android.article.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ArticleViewModel @Inject constructor(
  private val getArticleInteractor: GetArticleInteractor,
  private val articleViewMapper: ArticleViewMapper,
) : ViewModel() {
  private val _articleFlow =  MutableStateFlow<ViewState<ArticleView>>(ViewState.Empty())
  val articleFlow: StateFlow<ViewState<ArticleView>> = _articleFlow

  fun fetchArticle(id: String) {
    viewModelScope.launch {
      _articleFlow.emit(ViewState.Loading())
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
