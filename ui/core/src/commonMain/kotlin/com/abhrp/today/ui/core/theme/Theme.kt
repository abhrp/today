package com.abhrp.today.ui.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

val LightColors = lightColors(
  primary = md_theme_light_primary,
  onPrimary = md_theme_light_onPrimary,
  secondary = md_theme_light_secondary,
  onSecondary = md_theme_light_onSecondary,
  error = md_theme_light_error,
  onError = md_theme_light_onError,
  background = md_theme_light_background,
  onBackground = md_theme_light_onBackground,
  surface = md_theme_light_surface,
  onSurface = md_theme_light_onSurface,
)

val DarkColors = darkColors(
  primary = md_theme_dark_primary,
  onPrimary = md_theme_dark_onPrimary,
  secondary = md_theme_dark_secondary,
  onSecondary = md_theme_dark_onSecondary,
  error = md_theme_dark_error,
  onError = md_theme_dark_onError,
  background = md_theme_dark_background,
  onBackground = md_theme_dark_onBackground,
  surface = md_theme_dark_surface,
  onSurface = md_theme_dark_onSurface,
)

/**
 * Whether the system bars get their own color. Android draws light icons on them in both themes;
 * iOS picks icons for the current theme, so there the bars blend into the background.
 */
internal expect val coloredSystemBars: Boolean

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

  // The app draws edge to edge; paint the color behind the system bars here and keep content
  // clear of the bars and display cutouts.
  val systemBarColor = when {
    !coloredSystemBars -> colors.background
    useDarkTheme -> Color.Black
    else -> LightColors.primary
  }
  MaterialTheme(
    colors = colors,
    typography = appTypography(),
    shapes = Shapes,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(systemBarColor)
        .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      content()
    }
  }
}

