package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ImageTag(
  tagName: String,
  tagWidth: Int,
  tagHeight: Int,
  modifier: Modifier = Modifier,
  tagShape: Shape = RoundedCornerShape(0.dp),
) {
  Row(
    modifier = modifier
      .clip(tagShape)
      .defaultMinSize(minWidth = tagWidth.dp)
      .height(tagHeight.dp)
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