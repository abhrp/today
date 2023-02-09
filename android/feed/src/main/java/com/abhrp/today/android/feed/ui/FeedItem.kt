package com.abhrp.today.android.feed.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.android.core.components.utils.elapsedTime
import com.abhrp.today.android.core.components.views.DateView
import com.abhrp.today.android.core.components.views.Divider
import com.abhrp.today.android.core.components.views.NewsThumbnailWithTag
import com.abhrp.today.android.core.navigation.ArticleNav
import com.abhrp.today.common.entities.news_feed.NewsItem
import kotlinx.datetime.Instant

@Composable
fun FeedItem(viewItem: NewsItem, isLast: Boolean, navHostController: NavHostController) {
  Column(modifier = Modifier.clickable {
    ArticleNav
      .itemId(viewItem.itemId)
      .navigate(navHostController)
  }) {
    val current = LocalConfiguration.current
    val cardWidth = current.screenWidthDp.minus(16)
    val cardHeight = (cardWidth * 0.5).toInt()
    val tagWidth = cardWidth / 4
    val tagHeight = 48
    NewsThumbnailWithTag(
      imageUrl = viewItem.imageUrl,
      cardWidth = cardWidth,
      cardHeight = cardHeight,
      imageShape = RoundedCornerShape(8.dp),
      showTag = true,
      tagValue = viewItem.sectionName,
      tagWidth = tagWidth,
      tagHeight = tagHeight,
      tagShape =  RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 0.dp
      ),
      tagAlignment = Alignment.TopEnd,
    )
    FeedItemTitle(
      title = viewItem.title,
    )
    DateView(
      date = elapsedTime(instant = viewItem.date),
      color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f),
      textAlign = TextAlign.Start,
      style = MaterialTheme.typography.caption,
      modifier = Modifier.padding(vertical = 4.dp),
    )
    if (!isLast) {
      val dividerColor = MaterialTheme.colors.onBackground.copy(alpha = 0.5f)
      Divider(
        thickness = 2.dp,
        color = dividerColor,
        modifier = Modifier
          .padding(top = 4.dp, bottom = 12.dp)
          .fillMaxWidth(),
      )
    }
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