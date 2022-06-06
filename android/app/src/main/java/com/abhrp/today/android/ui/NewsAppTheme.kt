package com.abhrp.today.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import com.abhrp.today.android.core.components.AppTypography
import com.abhrp.today.android.core.components.DarkColors
import com.abhrp.today.android.core.components.LightColors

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

  MaterialTheme(
    colors = colors,
    typography = AppTypography,
    content = content
  )
}