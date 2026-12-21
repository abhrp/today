package com.abhrp.today.android.browser

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.abhrp.today.android.core.links.LinkPolicy
import com.abhrp.today.android.core.links.openExternally

class BrowserClient : WebViewClient() {

  companion object {
    fun isUrlAllowed(url: String): Boolean = LinkPolicy.isInAppBrowsable(url)
  }

  override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
    val requestUrl = request?.url?.toString() ?: return true
    if (isUrlAllowed(requestUrl)) return false
    // Only allowlisted pages load in the WebView; hand the rest to Custom Tabs instead of
    // swallowing the tap.
    if (request.isForMainFrame && request.hasGesture()) {
      view?.context?.openExternally(requestUrl)
    }
    return true
  }
}
