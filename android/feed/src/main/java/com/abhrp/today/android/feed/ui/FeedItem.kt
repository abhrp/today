package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.core.components.utils.elapsedTime
import com.abhrp.today.android.core.components.views.Divider
import com.abhrp.today.android.core.components.views.NetworkImage
import com.abhrp.today.android.core.entities.FeedNavigationItem
import com.abhrp.today.common.entities.news_feed.NewsItem
import kotlinx.datetime.Instant

@Composable
fun FeedItem(viewItem: NewsItem, isLast: Boolean, onNavigateToArticle: (item: FeedNavigationItem) -> Unit) {
  Column(modifier = Modifier.clickable {
    onNavigateToArticle.invoke(FeedNavigationItem(viewItem.id))
  }) {
    val current = LocalConfiguration.current
    val cardWidth = current.screenWidthDp.minus(16)
    val cardHeight = (cardWidth * 0.5).toInt()
    val tagWidth = cardWidth / 4
    val tagHeight = 48.dp
    Box(
      modifier = Modifier
        .width(cardWidth.dp)
        .height(cardHeight.dp)
    ) {
      FeedImage(
        cardWidth = cardWidth,
        cardHeight = cardHeight,
        imageUrl = viewItem.imageUrl,
      )
      FeedTag(
        tagName = viewItem.sectionName,
        tagWidth = tagWidth,
        tagHeight = tagHeight,
        modifier = Modifier.align(Alignment.TopEnd),
      )
    }
    FeedItemTitle(
      title = viewItem.title,
    )
    FeedItemDate(
      date = viewItem.date,
    )
    if (!isLast) {
      val dividerColor = MaterialTheme.colors.onBackground.copy(alpha = 0.5f)
      Divider(
        thickness = 2.dp,
        color = dividerColor,
        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
      )
    }
  }
}

@Composable
private fun FeedTag(tagName: String, tagWidth: Int, tagHeight: Dp, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier
      .clip(
        RoundedCornerShape(
          topStart = 0.dp,
          topEnd = 8.dp,
          bottomStart = 8.dp,
          bottomEnd = 0.dp
        )
      )
      .defaultMinSize(minWidth = tagWidth.dp)
      .height(tagHeight)
      .background(color = MaterialTheme.colors.primary),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = tagName,
      style = MaterialTheme.typography.subtitle1,
      color = MaterialTheme.colors.onPrimary,
      modifier = Modifier
        .wrapContentHeight()
        .wrapContentWidth()
        .padding(8.dp),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun FeedImage(
  cardWidth: Int,
  cardHeight: Int,
  imageUrl: String,
  modifier: Modifier = Modifier
) {
  Card(
    elevation = 8.dp,
    shape = RoundedCornerShape(size = 8.dp),
    modifier = Modifier
      .width(cardWidth.dp)
      .height(cardHeight.dp)
  ) {
    NetworkImage(
      url = imageUrl,
      contentScale = ContentScale.FillBounds,
      modifier = modifier
        .fillMaxWidth()
        .fillMaxHeight()
    )
  }
}

@Composable
fun FeedItemTitle(title: String, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = title,
      style = MaterialTheme.typography.body1,
      modifier = modifier.padding(top = 4.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colors.onBackground,
    )
  }
}

@Composable
fun FeedItemDate(date: Instant, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = elapsedTime(instant = date),
      style = MaterialTheme.typography.caption,
      modifier = modifier
        .padding(vertical = 4.dp),
      textAlign = TextAlign.Start,
      overflow = TextOverflow.Ellipsis,
      color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f)
    )
  }
}