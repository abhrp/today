package com.abhrp.today.android.article.presentation

import androidx.lifecycle.ViewModel
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.article.mapper.ArticleViewMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.main.interactors.get_article.GetArticleInteractor
import com.abhrp.today.main.interactors.get_article.GetNewsItemFromCacheInteractor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

@HiltViewModel
class ArticleViewModel @Inject constructor(
  private val getArticleInteractor: GetArticleInteractor,
  private val getNewsItemFromCacheInteractor: GetNewsItemFromCacheInteractor,
  private val articleViewMapper: ArticleViewMapper,
) : ViewModel() {
  fun fetchArticle(itemId: String? = null, articleId: String? = null): Flow<ViewState<ArticleView>> = flow {
    emit(ViewState.Loading())
    if (itemId.isNullOrBlank() && articleId.isNullOrBlank()) {
      emit(ViewState.Error("id cannot be null"))
    } else {
      val id = articleId ?: getNewsItemFromCacheInteractor.getNewsItem(itemId!!).id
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
