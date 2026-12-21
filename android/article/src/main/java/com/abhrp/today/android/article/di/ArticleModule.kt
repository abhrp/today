package com.abhrp.today.android.article.di

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.abhrp.today.android.article.presentation.ArticleViewModel
import com.abhrp.today.android.core.navigation.ArticleRoute
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val articleModule = module {
  // SavedStateHandle is the article destination's; its arguments decode to ArticleRoute.
  viewModel {
    ArticleViewModel(
      route = get<SavedStateHandle>().toRoute<ArticleRoute>(),
      getArticle = get(),
      getFeedItem = get(),
      observeArticleSaved = get(),
      saveArticle = get(),
      removeSavedArticle = get(),
    )
  }
}
