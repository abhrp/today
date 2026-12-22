package com.abhrp.today.ui.feed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.core.errors.message
import com.abhrp.today.ui.core.errors.toDomainError
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.feed_more_failed
import com.abhrp.today.ui.core.resources.feed_refresh_failed
import com.abhrp.today.ui.core.resources.retry
import com.abhrp.today.ui.core.views.ProgressLoader
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FeedList(newsItems: LazyPagingItems<NewsItem>, navHostController: NavHostController) {
  val refresh = newsItems.loadState.refresh
  val append = newsItems.loadState.append
  val refreshing = refresh is LoadState.Loading
  val pullState = rememberPullRefreshState(refreshing = refreshing, onRefresh = newsItems::refresh)
  Box(modifier = Modifier.fillMaxSize().pullRefresh(pullState)) {
    LazyColumn(
      contentPadding = PaddingValues(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)
    ) {
      if (refresh is LoadState.Error) {
        item(key = "refresh-error") {
          InlineError(stringResource(Res.string.feed_refresh_failed), refresh.error, newsItems::retry)
        }
      }
      items(
        count = newsItems.itemCount,
        key = newsItems.itemKey { it.itemId },
        contentType = newsItems.itemContentType()
      ) { index ->
        // null is a placeholder for an item not loaded yet; render nothing rather than crash.
        newsItems[index]?.let { item ->
          FeedItem(viewItem = item, isLast = false, navHostController = navHostController)
        }
      }
      when (append) {
        is LoadState.Loading -> item(key = "append-loading") {
          ProgressLoader(modifier = Modifier.fillMaxWidth().padding(16.dp))
        }
        is LoadState.Error -> item(key = "append-error") {
          InlineError(stringResource(Res.string.feed_more_failed), append.error, newsItems::retry)
        }
        is LoadState.NotLoading -> Unit
      }
    }
    PullRefreshIndicator(refreshing, pullState, Modifier.align(Alignment.TopCenter))
  }
}

/** A failure that leaves the stories already loaded on screen. */
@Composable
private fun InlineError(title: String, error: Throwable, onRetry: () -> Unit) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth().padding(8.dp),
  ) {
    Text(text = title, style = MaterialTheme.typography.subtitle1, color = MaterialTheme.colors.onBackground)
    Text(
      text = error.toDomainError().message(),
      style = MaterialTheme.typography.body2,
      color = MaterialTheme.colors.onBackground.copy(alpha = 0.8f),
      textAlign = TextAlign.Center,
    )
    TextButton(onClick = onRetry) {
      Text(text = stringResource(Res.string.retry))
    }
  }
}
