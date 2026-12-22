package com.abhrp.today.ui.stories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.core.utils.elapsedTime
import com.abhrp.today.ui.core.views.NewsThumbnailWithTag

/** A titled row of stories to swipe through, with a button such as "See all" next to the title. */
@Composable
fun StoryCarousel(
  title: String,
  stories: List<NewsItem>,
  onOpen: (NewsItem) -> Unit,
  actionLabel: String,
  onAction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = title,
        style = MaterialTheme.typography.h6,
        color = MaterialTheme.colors.onBackground,
        modifier = Modifier.weight(1f).semantics { heading() },
      )
      TextButton(onClick = onAction) { Text(actionLabel) }
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
      items(stories, key = { it.articleId }) { story -> StoryCard(story, onOpen = { onOpen(story) }) }
    }
  }
}

@Composable
private fun StoryCard(story: NewsItem, onOpen: () -> Unit) {
  Column(modifier = Modifier.width(220.dp).testTag("story.card").clickable(onClick = onOpen).padding(bottom = 8.dp)) {
    NewsThumbnailWithTag(imageUrl = story.imageUrl, aspectRatio = 5f / 3f, imageShape = RoundedCornerShape(8.dp))
    Text(
      text = story.title,
      style = MaterialTheme.typography.body2,
      color = MaterialTheme.colors.onBackground,
      minLines = 3,
      maxLines = 3,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(top = 6.dp),
    )
    Text(
      text = elapsedTime(instant = story.publishedAt),
      style = MaterialTheme.typography.caption,
      color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f),
    )
  }
}
