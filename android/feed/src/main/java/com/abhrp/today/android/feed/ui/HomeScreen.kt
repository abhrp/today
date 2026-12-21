package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.android.core.components.views.ErrorView
import com.abhrp.today.android.core.components.views.ProgressLoader
import com.abhrp.today.android.core.R
import com.abhrp.today.android.feed.presentation.FeedViewModel
import com.abhrp.today.common.entities.ResultState

@Composable
fun HomeScreen(
  navHostController: NavHostController,
) {
  val viewModel = hiltViewModel<FeedViewModel>()
  val items = viewModel.newsItems.collectAsLazyPagingItems()
  FeedList(newsItems = items, navHostController)
  items.apply {
    when {
      loadState.refresh is LoadState.Loading -> {
        ProgressLoader(
          modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
        )
      }
      loadState.refresh is LoadState.Error -> {
        val e = loadState.refresh as LoadState.Error
        ErrorView(
          error = stringResource(id = R.string.failure_message, e.error.message ?: ResultState.UNKNOWN_ERROR),
          onRetry = { retry() },
        )
      }
      loadState.append is LoadState.Error -> {
        val e = loadState.append as LoadState.Error
        ErrorView(
          error = stringResource(id = R.string.failure_message, e.error.message ?: ResultState.UNKNOWN_ERROR),
          onRetry = { retry() },
        )
      }
    }
  }
}
