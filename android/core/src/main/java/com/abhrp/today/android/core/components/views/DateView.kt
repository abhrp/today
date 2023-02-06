package com.abhrp.today.android.core.components.views

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun DateView(
  date: String,
  color: Color,
  modifier: Modifier = Modifier,
  textAlign: TextAlign = TextAlign.Start,
  style: TextStyle = MaterialTheme.typography.caption,
) {
  Row(modifier.fillMaxWidth()) {
    Text(
      text = date,
      style = style,
      modifier = modifier.fillMaxWidth(),
      textAlign = textAlign,
      overflow = TextOverflow.Ellipsis,
      color = color,
    )
  }
}