package com.abhrp.today.android.core.components.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.abhrp.today.android.core.R

@OptIn(ExperimentalTextApi::class)
val provider = GoogleFont.Provider(
  providerAuthority = "com.google.android.gms.fonts",
  providerPackage = "com.google.android.gms",
  certificates = R.array.com_google_android_gms_fonts_certs
)

@OptIn(ExperimentalTextApi::class)
val NewsReader = GoogleFont(name = "NewsReader")

@OptIn(ExperimentalTextApi::class)
val NewsReaderFontFamily = FontFamily(
  Font(googleFont = NewsReader, fontProvider = provider),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.Medium),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.Bold),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.ExtraBold),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.SemiBold),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.Light),
  Font(googleFont = NewsReader, fontProvider = provider, weight = FontWeight.ExtraLight),
)