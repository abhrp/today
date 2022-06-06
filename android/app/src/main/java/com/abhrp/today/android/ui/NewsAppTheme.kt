package com.abhrp.today.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.abhrp.today.android.core.components.AppTypography
import com.abhrp.today.android.core.components.DarkColors
import com.abhrp.today.android.core.components.LightColors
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
  if(useDarkTheme) {
    systemUiController.setSystemBarsColor(
      color = Color.Transparent,
    )
    systemUiController.setStatusBarColor(
      color = Color.Black
    )
    systemUiController.setNavigationBarColor(
      color = Color.Black
    )
  }
  MaterialTheme(
    colors = colors,
    typography = AppTypography,
    content = content
  )
}