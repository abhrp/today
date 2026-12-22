package com.abhrp.today.ui.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.newsreader
import org.jetbrains.compose.resources.Font

/** Newsreader, bundled as one variable font; each weight is an instance of its `wght` axis. */
@Composable
internal fun newsreaderFontFamily() = FontFamily(
  listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
    Font(
      resource = Res.font.newsreader,
      weight = weight,
      style = FontStyle.Normal,
      variationSettings = FontVariation.Settings(weight, FontStyle.Normal),
    )
  }
)
