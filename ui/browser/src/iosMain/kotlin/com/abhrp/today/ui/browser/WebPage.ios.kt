package com.abhrp.today.ui.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.abhrp.today.common.links.LinkPolicy
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import kotlinx.coroutines.delay
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationTypeLinkActivated
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun WebPage(
  url: String,
  state: BrowserState,
  openExternally: (String) -> Unit,
  modifier: Modifier,
) {
  // Remembered because the web view only holds its delegate weakly.
  val delegate = remember(url) { BrowserDelegate(openExternally) }
  val webView = remember(url) {
    WKWebView(frame = CGRectZero.readValue(), configuration = WKWebViewConfiguration()).apply {
      allowsBackForwardNavigationGestures = true
      navigationDelegate = delegate
      NSURL.URLWithString(url)?.let { loadRequest(NSURLRequest(uRL = it)) }
    }
  }
  DisposableEffect(webView) {
    state.goBack = { webView.goBack() }
    state.goForward = { webView.goForward() }
    onDispose {
      state.goBack = {}
      state.goForward = {}
      webView.stopLoading()
    }
  }
  // These are key-value observed properties, which Kotlin cannot observe without an Objective-C
  // shim. Reading them a few times a second is cheap, and unchanged values do not recompose.
  LaunchedEffect(webView) {
    while (true) {
      state.title = webView.title.orEmpty()
      state.progress = webView.estimatedProgress.toFloat()
      state.canGoBack = webView.canGoBack
      state.canGoForward = webView.canGoForward
      webView.URL?.absoluteString?.let { state.url = it }
      delay(200.milliseconds)
    }
  }
  UIKitView(
    factory = { webView },
    modifier = modifier,
    // Off by default, which would hide the page from VoiceOver.
    properties = UIKitInteropProperties(isNativeAccessibilityEnabled = true),
  )
}

private class BrowserDelegate(
  private val openExternally: (String) -> Unit,
) : NSObject(), WKNavigationDelegateProtocol {
  override fun webView(
    webView: WKWebView,
    decidePolicyForNavigationAction: WKNavigationAction,
    decisionHandler: (WKNavigationActionPolicy) -> Unit,
  ) {
    val action = decidePolicyForNavigationAction
    val url = action.request.URL?.absoluteString
    val isSubframe = action.targetFrame?.mainFrame == false
    when {
      url == null -> decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
      // Frames (ads, embeds) are the page's business; the page itself must stay allowlisted.
      isSubframe || LinkPolicy.isInAppBrowsable(url) ->
        decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
      else -> {
        decisionHandler(WKNavigationActionPolicy.WKNavigationActionPolicyCancel)
        if (action.navigationType == WKNavigationTypeLinkActivated) openExternally(url)
      }
    }
  }
}
