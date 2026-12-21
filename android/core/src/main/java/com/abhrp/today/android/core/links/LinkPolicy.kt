package com.abhrp.today.android.core.links

import java.net.URI

/** Decides where a link from article content is opened. Pure JVM, so it is unit tested. */
object LinkPolicy {
  private const val ARTICLE_HOST = "www.theguardian.com"

  private val IN_APP_HOSTS = setOf(
    "www.theguardian.com",
    "theguardian.com",
    "amp.theguardian.com",
    "guardian.co.uk",
    "www.guardian.co.uk",
  )

  sealed interface Destination {
    /** A Guardian article the app can render natively, by its API id (the URL path). */
    data class Article(val articleId: String) : Destination
    /** An allowlisted https page for the in-app WebView. */
    data class InAppBrowser(val url: String) : Destination
    /** Anything else goes to Custom Tabs or another app; it is never dropped silently. */
    data class External(val url: String) : Destination
  }

  fun destinationFor(link: String): Destination {
    val uri = parse(link) ?: return Destination.External(link)
    val host = uri.host?.lowercase()
    val path = uri.path?.removePrefix("/")
    if (host == ARTICLE_HOST && !path.isNullOrBlank()) return Destination.Article(path)
    return if (isInAppBrowsable(link)) Destination.InAppBrowser(link) else Destination.External(link)
  }

  /** True only for https URLs on the allowlisted hosts. */
  fun isInAppBrowsable(url: String): Boolean {
    val uri = parse(url) ?: return false
    return uri.scheme?.lowercase() == "https" && uri.host?.lowercase() in IN_APP_HOSTS
  }

  private fun parse(url: String): URI? = runCatching { URI(url.trim()) }.getOrNull()
}
