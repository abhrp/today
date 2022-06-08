package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhrp.today.android.core.resource.ViewState.Empty
import com.abhrp.today.android.core.resource.ViewState.Error
import com.abhrp.today.android.core.resource.ViewState.Loading
import com.abhrp.today.android.core.resource.ViewState.Success
import com.abhrp.today.android.feed.R
import com.abhrp.today.android.feed.presentation.FeedViewModel
import com.abhrp.today.common.entities.NewsItem

@Composable
fun HomeScreen() {
  val viewModel = hiltViewModel<FeedViewModel>()

  when(val state = viewModel.newsFeedFlow.collectAsState().value) {
    is Loading -> {
      Text(
        text = stringResource(R.string.loading),
        modifier = Modifier.padding(16.dp)
      )
    }
    is Empty -> {
      Text(
        text = stringResource(R.string.empty_message),
        modifier = Modifier.padding(16.dp)
      )
    }
    is Success -> {
      val data = remember {state.data.orEmpty()}
      if (data.isNotEmpty()) {
        FeedList(newsItems = data)
      }
    }
    is Error -> {
      Text(
        text = stringResource(R.string.failure_message),
        modifier = Modifier.padding(16.dp)
      )
    }
  }
}

@Composable
fun FeedList(newsItems: List<NewsItem>) {
  val rememberState = rememberLazyListState()
  LazyColumn(contentPadding = PaddingValues(8.dp), state = rememberState, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 8.dp)) {
    items(count = newsItems.count()) {
      FeedItem(newsItem = newsItems[it])
    }
  }
}

@Preview
@Composable
fun FeedScreenPreview() {
  HomeScreen()
}