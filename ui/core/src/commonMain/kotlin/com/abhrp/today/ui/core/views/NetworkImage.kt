package com.abhrp.today.ui.core.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.placeholder
import org.jetbrains.compose.resources.painterResource

@Composable
fun NetworkImage(
  url: String?,
  modifier: Modifier = Modifier,
  placeholder: Painter = painterResource(Res.drawable.placeholder),
  contentScale: ContentScale = ContentScale.FillWidth,
  contentDescription: String? = null,
) {
  AsyncImage(
    model = url,
    contentDescription = contentDescription,
    modifier = modifier,
    contentScale = contentScale,
    placeholder = placeholder,
    error = placeholder,
    onError = {
      AppLogger.e("Error loading image for url -> $url")
    }
  )
}