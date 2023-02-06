package com.abhrp.today.android.article.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhrp.today.android.article.R
import com.abhrp.today.android.article.presentation.ArticleViewModel
import com.abhrp.today.android.core.components.views.ErrorView
import com.abhrp.today.android.core.components.views.NetworkImage
import com.abhrp.today.android.core.components.views.ProgressLoader
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Error
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.core.resource.ViewState.Success

@Composable
fun ArticleScreen(itemId: String) {
  val viewModel = hiltViewModel<ArticleViewModel>()
  viewModel.fetchArticle(itemId)

  val viewState by remember(viewModel) {
    viewModel.fetch(itemId)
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
        ArticleLayout(data = articleView)
      }
    }
    is Error -> {
      ErrorView(error = stringResource(id = R.string.failure_message, viewState.error.toString()))
    }
    is Empty -> {

    }
  }
}

@Preview
@Composable
fun ArticleScreenPreview() {
  ArticleScreen("")
}