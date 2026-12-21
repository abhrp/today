package com.abhrp.today.common.links

/**
 * Decides where a link from article content is opened. Shared, so Android and iOS route links
 * the same way, and unit tested on both.
 */
object LinkPolicy {
  private const val ARTICLE_HOST = "www.theguardian.com"

  private val IN_APP_HOSTS = setOf(
    "www.theguardian.com",
    "theguardian.com",
    "amp.theguardian.com",
    "guardian.co.uk",
    "www.guardian.co.uk",
  )

  /**
   * Guardian content ids carry their publication date: `world/2026/dec/21/slug`, and also
   * `uk-news/live/2026/dec/21/slug` or `world/video/2026/dec/21/slug`. Profile, tag and section
   * pages (`profile/jamiegrierson`, `world/ukraine`, `uk`) have no date and are not content the
   * API can return, so they open in the in-app browser instead.
   */
  private val CONTENT_ID = Regex("""^[a-z0-9-]+(?:/[a-z0-9-]+)*/\d{4}/[a-z]{3}/\d{2}/[^/]+$""")

  sealed interface Destination {
    /** A Guardian article the app can render natively, by its API id (the URL path). */
    data class Article(val articleId: String) : Destination
    /** An allowlisted https page for the in-app browser. */
    data class InAppBrowser(val url: String) : Destination
    /** Anything else goes to the system browser or another app; it is never dropped silently. */
    data class External(val url: String) : Destination
  }

  fun destinationFor(link: String): Destination {
    val uri = parse(link) ?: return Destination.External(link)
    val path = uri.path.trim('/')
    if (uri.host == ARTICLE_HOST && CONTENT_ID.matches(path)) return Destination.Article(path)
    return if (isInAppBrowsable(link)) Destination.InAppBrowser(link) else Destination.External(link)
  }

  /** True only for https URLs on the allowlisted hosts. */
  fun isInAppBrowsable(url: String): Boolean {
    val uri = parse(url) ?: return false
    return uri.scheme == "https" && uri.host in IN_APP_HOSTS
  }

  private class Parts(val scheme: String, val host: String?, val path: String)

  /** RFC 3986 appendix B: scheme, authority, path, query, fragment. */
  private val URI_PARTS = Regex("""^([A-Za-z][A-Za-z0-9+.\-]*):(?://([^/?#]*))?([^?#]*)(?:\?[^#]*)?(?:#.*)?$""")

  /** Characters a URI may never contain unescaped; such links are treated as malformed. */
  private const val ILLEGAL = " \t\r\n<>\"{}|\\^`"

  /** Absolute URIs only; null for anything malformed, like java.net.URI rejecting it. */
  private fun parse(link: String): Parts? {
    val text = link.trim()
    if (text.any { it in ILLEGAL }) return null
    val match = URI_PARTS.matchEntire(text) ?: return null
    val (scheme, authority, path) = match.destructured
    val host = authority
      .substringAfterLast('@')
      .let { if (it.startsWith("[")) it.substringBefore(']') + "]" else it.substringBefore(':') }
      .lowercase()
      .ifEmpty { null }
    return Parts(scheme = scheme.lowercase(), host = host, path = path)
  }
}
