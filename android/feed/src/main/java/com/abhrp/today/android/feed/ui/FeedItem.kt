package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.core.components.theme.AppTypography
import com.abhrp.today.android.core.components.views.Divider
import com.abhrp.today.android.core.components.views.NetworkImage
import com.abhrp.today.common.entities.NewsItem

@Composable
fun FeedItem(newsItem: NewsItem) {
  Column {
    Card(
      elevation = 4.dp,
      shape = RoundedCornerShape(size = 4.dp),
    ) {
      NetworkImage(url = newsItem.imageUrl)
    }
    FeedItemTitle(title = newsItem.title)
    FeedItemDate(date = newsItem.date)
    Divider(
      thickness = 1.dp,
      color = MaterialTheme.colors.onBackground,
    )
  }
}

@Composable
fun FeedItemTitle(title: String) {
  Row {
    Text(
      text = title,
      style = MaterialTheme.typography.body1,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colors.onBackground
    )
  }
}

@Composable
fun FeedItemDate(date: String) {
  Row(
    modifier = Modifier.padding(vertical = 4.dp)
  ) {
    Text(
      text = date,
      style = MaterialTheme.typography.caption,
      modifier = Modifier
        .padding(horizontal = 12.dp)
        .padding(bottom = 4.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colors.onSurface
    )
  }
}