package com.abhrp.today.android.article.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.abhrp.today.android.core.R
import com.abhrp.today.android.article.presentation.ArticleViewModel
import com.abhrp.today.android.core.components.views.ErrorView
import com.abhrp.today.android.core.components.views.ProgressLoader
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Error
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.core.resource.ViewState.Success

@Composable
fun ArticleScreen(
  navHostController: NavHostController,
  viewModel: ArticleViewModel = hiltViewModel(),
) {
  // The ViewModel reads itemId/articleId from the back stack entry's SavedStateHandle.
  val viewState by viewModel.state.collectAsState()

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
      ErrorView(
        error = stringResource(id = R.string.failure_message, viewState.error.orEmpty()),
        onRetry = viewModel::retry,
      )
    }
    is Empty -> {

    }
  }
}
