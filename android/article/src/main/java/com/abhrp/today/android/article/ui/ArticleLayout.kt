package com.abhrp.today.android.article.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.core.components.views.NetworkImage

@Composable
fun ArticleLayout(data: ArticleView, modifier: Modifier = Modifier) {
  Column {
    val current = LocalConfiguration.current
    val imageWidth = current.screenWidthDp
    val imageHeight = (imageWidth * 0.5).toInt()
    ArticleImage(url = data.headerImageUrl, width = imageWidth, height = imageHeight)
  }
}

@Composable
fun ArticleImage(url: String, width: Int, height: Int, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .width(width.dp)
      .height(height.dp)
  ) {
    NetworkImage(
      url = url,
      contentScale = ContentScale.FillBounds,
      modifier = Modifier
        .fillMaxHeight()
        .fillMaxWidth()
    )
  }
}