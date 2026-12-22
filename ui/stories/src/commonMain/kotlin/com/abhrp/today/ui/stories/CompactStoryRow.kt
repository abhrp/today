package com.abhrp.today.ui.stories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abhrp.today.domain.model.NewsItem
import com.abhrp.today.ui.core.utils.elapsedTime
import com.abhrp.today.ui.core.views.NewsThumbnailWithTag

/** A story in a short list below other content: small image beside the headline. */
@Composable
fun CompactStoryRow(story: NewsItem, onOpen: () -> Unit, modifier: Modifier = Modifier) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 6.dp, vertical = 8.dp),
  ) {
    NewsThumbnailWithTag(
      imageUrl = story.imageUrl,
      aspectRatio = 4f / 3f,
      imageShape = RoundedCornerShape(8.dp),
      modifier = Modifier.width(96.dp),
    )
    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
      Text(
        text = story.title,
        style = MaterialTheme.typography.body2,
        color = MaterialTheme.colors.onBackground,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = elapsedTime(instant = story.publishedAt),
        style = MaterialTheme.typography.caption,
        color = MaterialTheme.colors.onSurface.copy(alpha = 0.8f),
      )
    }
  }
}
