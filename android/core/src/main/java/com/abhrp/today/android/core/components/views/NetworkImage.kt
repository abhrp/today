package com.abhrp.today.android.core.components.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import coil.compose.AsyncImage

@Composable
fun NetworkImage(
  url: String?,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
) {
  AsyncImage(model = url, contentDescription = contentDescription, modifier = modifier)
}