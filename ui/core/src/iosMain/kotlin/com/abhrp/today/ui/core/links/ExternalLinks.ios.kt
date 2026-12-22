package com.abhrp.today.ui.core.links

import androidx.compose.runtime.Composable
import com.abhrp.today.common.logging.AppLogger
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

@Composable
actual fun rememberExternalLinkOpener(): (String) -> Unit = ::openExternally

fun openExternally(url: String) {
  val nsUrl = NSURL.URLWithString(url) ?: return AppLogger.e("Cannot open malformed link")
  UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any>()) { opened ->
    if (!opened) AppLogger.e("No app can open link with scheme ${nsUrl.scheme}")
  }
}
