package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun NewsThumbnailWithTag(
  imageUrl: String = "",
  cardWidth: Int,
  cardHeight: Int,
  modifier: Modifier = Modifier,
  imageShape: Shape = RoundedCornerShape(0.dp),
  showTag: Boolean = false,
  tagValue: String = "",
  tagWidth: Int = 0,
  tagHeight: Int = 0,
  tagShape: Shape = RoundedCornerShape(0.dp),
  tagAlignment: Alignment = Alignment.TopEnd
) {
  Box(
    modifier = modifier
      .width(cardWidth.dp)
      .height(cardHeight.dp)
  ) {
    NewsThumbnail(
      width = cardWidth,
      height = cardHeight,
      imageUrl = imageUrl,
      shape = imageShape,
    )
    if (showTag) {
      ImageTag(
        tagName = tagValue,
        tagWidth = tagWidth,
        tagHeight = tagHeight,
        tagShape = tagShape,
        modifier = Modifier
          .align(tagAlignment)
      )
    }
  }
}