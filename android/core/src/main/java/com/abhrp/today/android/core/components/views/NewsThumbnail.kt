package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun NewsThumbnail(
  width: Int,
  height: Int,
  imageUrl: String,
  shape: Shape,
  modifier: Modifier = Modifier
) {
  Card(
    elevation = 8.dp,
    shape = shape,
    modifier = Modifier
      .width(width.dp)
      .height(height.dp)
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