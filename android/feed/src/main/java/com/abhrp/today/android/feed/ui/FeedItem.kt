package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.core.components.AppTypography
import com.abhrp.today.common.entities.NewsItem

@Composable
fun FeedItem(newsItem: NewsItem) {
  FeedItemTitle(title = newsItem.title)
}

@Composable
fun FeedItemTitle(title: String) {
  Row {
    Text(
      text = title,
      style = AppTypography.body1,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
    )
  }
}