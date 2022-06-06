package com.abhrp.today.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.abhrp.today.android.core.components.AppTypography
import com.abhrp.today.android.core.components.DarkColors
import com.abhrp.today.android.core.components.LightColors
import com.abhrp.today.android.core.components.Shapes
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun NewsAppTheme(
  useDarkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colors = if (!useDarkTheme) {
    LightColors
  } else {
    DarkColors
  }

  val systemUiController = rememberSystemUiController()
  val systemBarColor = if(useDarkTheme) Color.Black else LightColors.primary
  systemUiController.setSystemBarsColor(
    color = systemBarColor,
  )
  val backgroundColor = if(useDarkTheme) DarkColors.background else LightColors.background

  MaterialTheme(
    colors = colors,
    typography = AppTypography,
    shapes = Shapes,
  ) {
    Box(modifier = Modifier.background(color = backgroundColor).fillMaxWidth().fillMaxHeight()) {
      content()
    }
  }
}