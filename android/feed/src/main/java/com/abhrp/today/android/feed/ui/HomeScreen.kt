package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.abhrp.today.android.core.components.views.ErrorView
import com.abhrp.today.android.core.components.views.ProgressLoader
import com.abhrp.today.android.core.entities.FeedNavigationItem
import com.abhrp.today.android.feed.R
import com.abhrp.today.android.feed.presentation.FeedViewModel
import com.abhrp.today.common.entities.news_feed.NewsItem

@Composable
fun HomeScreen(
  onNavigateToArticle: (item: FeedNavigationItem) -> Unit
) {
  val viewModel = hiltViewModel<FeedViewModel>()
  val items = viewModel.newsItems.collectAsLazyPagingItems()
  FeedList(newsItems = items, onNavigateToArticle)
  items.apply {
    when {
      loadState.refresh is LoadState.Loading -> {
        ProgressLoader(
          modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
        )
      }
      loadState.append is LoadState.Error -> {
        val e = items.loadState.append as LoadState.Error
        ErrorView(error = stringResource(id = R.string.failure_message, e.error.toString()))
      }
    }
  }
}

@Preview
@Composable
fun FeedScreenPreview() {
  HomeScreen {}
}