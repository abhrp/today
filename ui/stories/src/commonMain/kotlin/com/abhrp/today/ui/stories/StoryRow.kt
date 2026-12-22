package com.abhrp.today.ui.stories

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abhrp.today.ui.core.utils.elapsedTime
import com.abhrp.today.ui.core.views.DateView
import com.abhrp.today.ui.core.views.Divider
import com.abhrp.today.ui.core.views.NewsThumbnailWithTag
import com.abhrp.today.ui.core.navigation.navigateToArticle
import com.abhrp.today.domain.model.NewsItem

/** A story in a full-width list: large image, headline and age. */
@Composable
fun StoryRow(viewItem: NewsItem, isLast: Boolean, navHostController: NavHostController) {
  Column(modifier = Modifier.testTag("feed.row").clickable {
    navHostController.navigateToArticle(itemId = viewItem.itemId, articleId = viewItem.articleId)
  }) {
    NewsThumbnailWithTag(
      imageUrl = viewItem.imageUrl,
      aspectRatio = 2f,
      imageShape = RoundedCornerShape(8.dp),
      showTag = true,
      tagValue = viewItem.sectionName,
      tagShape =  RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 0.dp
      ),
      tagAlignment = Alignment.TopEnd,
    )
    StoryTitle(
      title = viewItem.title,
    )
    DateView(
      date = elapsedTime(instant = viewItem.publishedAt),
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
private fun StoryTitle(title: String, modifier: Modifier = Modifier) {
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
