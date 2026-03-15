package com.abhrp.today.android.browser

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserView(navHostController: NavHostController, url: String) {
  if (!BrowserClient.isUrlAllowed(url)) return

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
      webChromeClient = WebChromeClient()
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
