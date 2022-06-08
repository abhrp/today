package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.core.components.views.Divider
import com.abhrp.today.android.core.components.views.NetworkImage
import com.abhrp.today.common.entities.NewsItem

@Composable
fun FeedItem(newsItem: NewsItem) {
  Column {
    val current = LocalConfiguration.current
    val cardWidth = current.screenWidthDp.minus(16)
    val cardHeight = (cardWidth * 0.5).toInt()
    Card(
      elevation = 8.dp,
      shape = RoundedCornerShape(size = 8.dp),
      modifier = Modifier.width(cardWidth.dp).height(cardHeight.dp)
    ) {
      NetworkImage(url = newsItem.imageUrl, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxWidth().fillMaxHeight())
    }
    FeedItemTitle(title = newsItem.title)
    FeedItemDate(date = newsItem.date)
    val dividerColor = MaterialTheme.colors.onBackground.copy(alpha = 0.5f)
    Divider(
      thickness = 2.dp,
      color = dividerColor,
      modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
    )
  }
}

@Composable
fun FeedItemTitle(title: String) {
  Row {
    Text(
      text = title,
      style = MaterialTheme.typography.subtitle1,
      modifier = Modifier.padding(top = 4.dp),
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
        .padding(top = 4.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f)
    )
  }
}