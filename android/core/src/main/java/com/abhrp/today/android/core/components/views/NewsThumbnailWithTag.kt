package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A full-width thumbnail with an optional section tag. Sized from the space the parent gives it,
 * not from the screen, so it is right in split screen, on foldables and inside padded lists.
 *
 * @param aspectRatio width / height of the image.
 * @param tagMinWidthFraction minimum tag width as a fraction of the thumbnail width.
 */
@Composable
fun NewsThumbnailWithTag(
  imageUrl: String = "",
  aspectRatio: Float,
  modifier: Modifier = Modifier,
  imageShape: Shape = RoundedCornerShape(0.dp),
  showTag: Boolean = false,
  tagValue: String = "",
  tagMinWidthFraction: Float = 0.25f,
  tagHeight: Dp = 48.dp,
  tagShape: Shape = RoundedCornerShape(0.dp),
  tagAlignment: Alignment = Alignment.TopEnd
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(aspectRatio)
  ) {
    NewsThumbnail(
      imageUrl = imageUrl,
      shape = imageShape,
    )
    if (showTag) {
      ImageTag(
        tagName = tagValue,
        tagHeight = tagHeight,
        tagShape = tagShape,
        modifier = Modifier
          .align(tagAlignment)
          .widthIn(min = maxWidth * tagMinWidthFraction)
      )
    }
  }
}
