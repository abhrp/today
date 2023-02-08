package com.abhrp.today.android.article.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.abhrp.today.android.article.R
import com.abhrp.today.android.article.presentation.ArticleViewModel
import com.abhrp.today.android.core.components.views.ErrorView
import com.abhrp.today.android.core.components.views.ProgressLoader
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Error
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.core.resource.ViewState.Success

@Composable
fun ArticleScreen(navHostController: NavHostController, itemId: String? = null, articleId: String? = null) {
  val viewModel = hiltViewModel<ArticleViewModel>()
  val viewState by remember(viewModel) {
    viewModel.fetchArticle(itemId, articleId)
  }.collectAsState(initial = Empty())

  when (viewState) {
    is Loading -> {
      ProgressLoader(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight()
      )
    }
    is Success -> {
      val articleView = viewState.data
      if (articleView != null) {
        ArticleLayout(navHostController, data = articleView)
      }
    }
    is Error -> {
      ErrorView(error = stringResource(id = R.string.failure_message, viewState.error.toString()))
    }
    is Empty -> {

    }
  }
}
