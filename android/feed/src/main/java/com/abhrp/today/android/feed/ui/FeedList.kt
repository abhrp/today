package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.abhrp.today.common.entities.news_feed.NewsItem

@Composable
fun FeedList(newsItems: LazyPagingItems<NewsItem>, navHostController: NavHostController) {
  LazyColumn(
    contentPadding = PaddingValues(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.padding(horizontal = 8.dp)
  ) {
    items(
      count = newsItems.itemCount,
      key = newsItems.itemKey(),
      contentType = newsItems.itemContentType()
    ) { index ->
      FeedItem(viewItem = newsItems[index]!!, isLast = false, navHostController = navHostController)
    }
  }
}