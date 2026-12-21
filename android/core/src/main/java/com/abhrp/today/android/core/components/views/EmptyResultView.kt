package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun EmptyResultView(imageVector: ImageVector, modifier: Modifier = Modifier) {
  Box(
    modifier
      .fillMaxHeight()
      .fillMaxWidth()
  ) {
    Icon(
      imageVector = Icons.Filled.HourglassEmpty,
      contentDescription = null,
      modifier = Modifier
        .align(Alignment.Center)
        .padding(20.dp)
        .fillMaxWidth()
        .aspectRatio(1f),
      tint = MaterialTheme.colors.onBackground
    )
  }
}