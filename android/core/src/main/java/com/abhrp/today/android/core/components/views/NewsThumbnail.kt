package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/** Fills the space its parent gives it; the image is cropped to that shape, never stretched. */
@Composable
fun NewsThumbnail(
  imageUrl: String,
  shape: Shape,
  modifier: Modifier = Modifier
) {
  Card(
    elevation = 8.dp,
    shape = shape,
    modifier = modifier.fillMaxSize()
  ) {
    NetworkImage(
      url = imageUrl,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize()
    )
  }
}
