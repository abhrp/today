package com.abhrp.today.ui.stories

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
import com.abhrp.today.ui.core.resources.failure_message
import com.abhrp.today.ui.core.resources.feed_more_failed
import com.abhrp.today.ui.core.resources.feed_refresh_failed
import com.abhrp.today.ui.core.resources.retry
import com.abhrp.today.ui.core.views.ErrorView
import com.abhrp.today.ui.core.views.ProgressLoader
import org.jetbrains.compose.resources.stringResource

/**
 * A paged list of stories with pull to refresh; [onRefresh] is for what is shown around the list,
 * such as the [header] above the first story. Before the first story arrives it shows progress,
 * an error with Retry, or [empty] when there is nothing to list.
 */
@Composable
fun PagedStories(
  items: LazyPagingItems<NewsItem>,
  navHostController: NavHostController,
  onRefresh: () -> Unit = {},
  header: @Composable () -> Unit = {},
  empty: @Composable () -> Unit = {},
) {
  val refresh = items.loadState.refresh
  when {
    // With stories on screen, loading and failures are shown in the list instead.
    items.itemCount > 0 -> StoryList(items, navHostController, onRefresh, header)
    refresh is LoadState.Error -> ErrorView(
      error = stringResource(Res.string.failure_message, refresh.error.toDomainError().message()),
      onRetry = items::retry,
    )
    refresh is LoadState.Loading -> ProgressLoader(modifier = Modifier.fillMaxSize())
    else -> empty()
  }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun StoryList(
  newsItems: LazyPagingItems<NewsItem>,
  navHostController: NavHostController,
  onRefresh: () -> Unit,
  header: @Composable () -> Unit,
) {
  val refresh = newsItems.loadState.refresh
  val append = newsItems.loadState.append
  val refreshing = refresh is LoadState.Loading
  val pullState = rememberPullRefreshState(
    refreshing = refreshing,
    onRefresh = {
      newsItems.refresh()
      onRefresh()
    },
  )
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
      // Always there, even while empty: were it added later, the list would stay at the first story
      // and leave the header out of sight above it.
      item(key = "header") { header() }
      items(
        count = newsItems.itemCount,
        key = newsItems.itemKey { it.articleId },
        contentType = newsItems.itemContentType()
      ) { index ->
        // null is a placeholder for an item not loaded yet; render nothing rather than crash.
        newsItems[index]?.let { item ->
          StoryRow(viewItem = item, isLast = false, navHostController = navHostController)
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
