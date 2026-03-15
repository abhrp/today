package com.abhrp.today.android.browser

import android.webkit.WebResourceRequest
import android.webkit.WebViewClient

class BrowserClient : WebViewClient() {

  companion object {
    private val ALLOWED_SCHEMES = setOf("https")
    private val ALLOWED_HOSTS = setOf(
      "www.theguardian.com",
      "theguardian.com",
      "amp.theguardian.com",
      "guardian.co.uk",
      "www.guardian.co.uk",
    )

    fun isUrlAllowed(url: String): Boolean {
      val uri = android.net.Uri.parse(url)
      val scheme = uri.scheme?.lowercase() ?: return false
      val host = uri.host?.lowercase() ?: return false
      return scheme in ALLOWED_SCHEMES && host in ALLOWED_HOSTS
    }
  }

  override fun shouldOverrideUrlLoading(view: android.webkit.WebView?, request: WebResourceRequest?): Boolean {
    val requestUrl = request?.url?.toString() ?: return true
    if (!isUrlAllowed(requestUrl)) {
      return true
    }
    return false
  }
}
