package com.abhrp.today.android.browser

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.abhrp.today.android.core.links.openExternally
import com.abhrp.today.common.logging.AppLogger

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserView(navHostController: NavHostController, url: String) {
  if (!BrowserClient.isUrlAllowed(url)) {
    // Not for the WebView: open it outside the app and leave this empty destination.
    val context = LocalContext.current
    LaunchedEffect(url) {
      context.openExternally(url)
      navHostController.popBackStack()
    }
    return
  }

  AndroidView(factory = {
    WebView(it).apply {
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
      )
      settings.javaScriptEnabled = true
      settings.builtInZoomControls = true
      settings.allowFileAccess = false
      settings.allowContentAccess = false
      webChromeClient = object : WebChromeClient() {
        // Unhandled console messages go to logcat as "chromium" lines, in release builds too.
        // Route them through AppLogger, which drops debug output in release.
        override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
          AppLogger.d("WebView console: ${consoleMessage.message()}")
          return true
        }
      }
      webViewClient = BrowserClient()
      loadUrl(url)
    }
  },
  update = {
    if (BrowserClient.isUrlAllowed(url)) {
      it.loadUrl(url)
    }
  })
}
