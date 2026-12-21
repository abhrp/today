package com.abhrp.today.android.core.links

import com.abhrp.today.android.core.links.LinkPolicy.Destination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkPolicyTest {

  @Test
  fun guardianArticleOpensNatively() {
    assertEquals(
      Destination.Article("world/2026/dec/21/story"),
      LinkPolicy.destinationFor("https://www.theguardian.com/world/2026/dec/21/story"),
    )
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
}
