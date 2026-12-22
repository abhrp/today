package com.abhrp.today.ui.feed.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.core.errors.message
import com.abhrp.today.ui.core.errors.toDomainError
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.failure_message
import com.abhrp.today.ui.core.views.ErrorView
import com.abhrp.today.ui.core.views.ProgressLoader
import com.abhrp.today.ui.feed.presentation.FeedViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(navHostController: NavHostController) {
  val viewModel = koinViewModel<FeedViewModel>()
  HomeContent(viewModel.newsItems.collectAsLazyPagingItems(), navHostController)
}

@Composable
internal fun HomeContent(items: LazyPagingItems<NewsItem>, navHostController: NavHostController) {
  val refresh = items.loadState.refresh
  when {
    // With stories on screen, loading and failures are shown in the list instead.
    items.itemCount > 0 -> FeedList(items, navHostController)
    refresh is LoadState.Error -> ErrorView(
      error = stringResource(Res.string.failure_message, refresh.error.toDomainError().message()),
      onRetry = items::retry,
    )
    refresh is LoadState.Loading -> ProgressLoader(modifier = Modifier.fillMaxSize())
  }
}
