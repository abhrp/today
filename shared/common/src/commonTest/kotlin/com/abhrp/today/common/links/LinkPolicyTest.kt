package com.abhrp.today.common.links

import com.abhrp.today.common.links.LinkPolicy.Destination
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class LinkPolicyTest {

  @Test
  fun guardianArticleOpensNatively() {
    assertEquals(
      Destination.Article("world/2026/dec/21/story"),
      LinkPolicy.destinationFor("https://www.theguardian.com/world/2026/dec/21/story"),
    )
  }

  @Test
  fun liveBlogsVideosAndTrailingSlashesOpenNatively() {
    assertEquals(
      Destination.Article("uk-news/live/2026/dec/21/story"),
      LinkPolicy.destinationFor("https://www.theguardian.com/uk-news/live/2026/dec/21/story"),
    )
    assertEquals(
      Destination.Article("world/video/2026/dec/21/story"),
      LinkPolicy.destinationFor("https://www.theguardian.com/world/video/2026/dec/21/story/"),
    )
  }

  @Test
  fun guardianPagesThatAreNotArticlesUseInAppBrowser() {
    // The content API answers these with HTTP 400, so opening them natively showed an error.
    listOf(
      "https://www.theguardian.com/profile/jamiegrierson",
      "https://www.theguardian.com/world/ukraine",
      "https://www.theguardian.com/uk",
      "https://www.theguardian.com/",
    ).forEach { url -> assertEquals(Destination.InAppBrowser(url), LinkPolicy.destinationFor(url), url) }
  }

  @Test
  fun otherGuardianHostUsesInAppBrowser() {
    val url = "https://amp.theguardian.com/world/2026/dec/21/story"
    assertEquals(Destination.InAppBrowser(url), LinkPolicy.destinationFor(url))
  }

  @Test
  fun outsideSiteOpensExternally() {
    // Before the fix this went to the in-app browser, which refused it and showed a blank page.
    val url = "https://www.ilpost.it/2026/12/17/500-euro-sicilia/"
    assertEquals(Destination.External(url), LinkPolicy.destinationFor(url))
  }

  @Test
  fun nonWebSchemesOpenExternally() {
    assertEquals(Destination.External("mailto:news@example.com"), LinkPolicy.destinationFor("mailto:news@example.com"))
  }

  @Test
  fun malformedLinkOpensExternallyInsteadOfThrowing() {
    assertEquals(Destination.External("https://exa mple.com"), LinkPolicy.destinationFor("https://exa mple.com"))
  }

  @Test
  fun inAppBrowserRequiresHttpsAndAllowlistedHost() {
    assertTrue(LinkPolicy.isInAppBrowsable("https://www.theguardian.com/uk"))
    assertFalse(LinkPolicy.isInAppBrowsable("http://www.theguardian.com/uk"))
    assertFalse(LinkPolicy.isInAppBrowsable("https://theguardian.com.evil.example/uk"))
    assertFalse(LinkPolicy.isInAppBrowsable("javascript:alert(1)"))
  }

  @Test
  fun hostIsTheAuthorityHostNotUserInfoOrPort() {
    // A Guardian-looking user-info part must not make another host trusted.
    val tricked = "https://www.theguardian.com@evil.example/world/story"
    assertEquals(Destination.External(tricked), LinkPolicy.destinationFor(tricked))
    assertEquals(
      Destination.Article("world/2026/dec/21/story"),
      LinkPolicy.destinationFor("https://WWW.TheGuardian.com:443/world/2026/dec/21/story?page=2#block-1"),
    )
  }

  @Test
  fun relativeLinkOpensExternally() {
    assertEquals(Destination.External("/world/story"), LinkPolicy.destinationFor("/world/story"))
  }
}
