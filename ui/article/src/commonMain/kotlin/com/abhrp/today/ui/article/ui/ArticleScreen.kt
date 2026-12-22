package com.abhrp.today.ui.article.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.abhrp.today.ui.article.presentation.ArticleViewModel
import com.abhrp.today.ui.core.errors.message
import com.abhrp.today.ui.core.resource.ViewState
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.failure_message
import com.abhrp.today.ui.core.views.ErrorView
import com.abhrp.today.ui.core.views.ProgressLoader
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ArticleScreen(navHostController: NavHostController) {
  ArticleContent(navHostController, viewModel = koinViewModel())
}

@Composable
internal fun ArticleContent(navHostController: NavHostController, viewModel: ArticleViewModel) {
  // The ViewModel reads its ArticleRoute from the back stack entry's SavedStateHandle.
  when (val viewState = viewModel.state.collectAsState().value) {
    ViewState.Loading -> {
      ProgressLoader(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight()
      )
    }
    is ViewState.Success -> {
      val isSaved by viewModel.isSaved.collectAsState()
      val related by viewModel.related.collectAsState()
      ArticleLayout(
        navHostController,
        data = viewState.data,
        isSaved = isSaved,
        onToggleSaved = viewModel::toggleSaved,
        related = related,
        onEndReached = viewModel::loadRelated,
      )
    }
    is ViewState.Error -> {
      ErrorView(
        error = stringResource(Res.string.failure_message, viewState.error.message()),
        onRetry = viewModel::retry,
      )
    }
  }
}
