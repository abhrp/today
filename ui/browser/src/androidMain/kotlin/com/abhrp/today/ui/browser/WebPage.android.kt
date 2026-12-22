package com.abhrp.today.ui.browser

import android.annotation.SuppressLint
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.abhrp.today.common.links.LinkPolicy
import com.abhrp.today.common.logging.AppLogger

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal actual fun WebPage(
  url: String,
  state: BrowserState,
  openExternally: (String) -> Unit,
  modifier: Modifier,
) = key(url) {
  AndroidView(
    modifier = modifier,
    factory = { context ->
      WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        webChromeClient = BrowserChromeClient(state)
        webViewClient = BrowserClient(state, openExternally)
        state.goBack = ::goBack
        state.goForward = ::goForward
        loadUrl(url)
      }
    },
    onRelease = { webView ->
      state.goBack = {}
      state.goForward = {}
      webView.destroy()
    },
  )
}

private class BrowserChromeClient(private val state: BrowserState) : WebChromeClient() {
  override fun onProgressChanged(view: WebView, newProgress: Int) {
    state.progress = newProgress / 100f
  }

  override fun onReceivedTitle(view: WebView, title: String?) {
    state.title = title.orEmpty()
  }

  // Unhandled console messages go to logcat as "chromium" lines, in release builds too.
  // Route them through AppLogger, which drops debug output in release.
  override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
    AppLogger.d("WebView console: ${consoleMessage.message()}")
    return true
  }
}

private class BrowserClient(
  private val state: BrowserState,
  private val openExternally: (String) -> Unit,
) : WebViewClient() {
  override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
    val url = request.url.toString()
    if (LinkPolicy.isInAppBrowsable(url)) return false
    // Hand the page to the browser instead of swallowing the tap.
    if (request.isForMainFrame && request.hasGesture()) openExternally(url)
    return true
  }

  override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
    state.canGoBack = view.canGoBack()
    state.canGoForward = view.canGoForward()
    if (url != null) state.url = url
  }
}
