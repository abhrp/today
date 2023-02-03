package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemsIndexed
import com.abhrp.today.common.entities.news_feed.NewsItem

@Composable
fun FeedList(newsItems: LazyPagingItems<NewsItem>) {
  val rememberState = rememberLazyListState()
  LazyColumn(
    contentPadding = PaddingValues(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.padding(horizontal = 8.dp)
  ) {
//    items(count = newsItems.count()) {
//      val isLast = newsItems.lastIndex == it
//      FeedItem(viewItem = newsItems[it], isLast = isLast)
//    }
    itemsIndexed(newsItems) { index, value ->
      FeedItem(viewItem = value!!, isLast = false)
    }
  }
}