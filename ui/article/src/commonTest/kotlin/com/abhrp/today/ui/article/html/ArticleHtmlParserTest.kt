package com.abhrp.today.ui.article.html

import com.abhrp.today.ui.article.html.BodyBlock.Format
import com.abhrp.today.ui.article.html.BodyBlock.Style
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleHtmlParserTest {
  private fun texts(html: String) = parseArticleHtml(html).map { (it as BodyBlock.Text).text }

  /** Formatted parts as text to format, which reads better than offsets. */
  private fun formats(block: BodyBlock) =
    (block as BodyBlock.Text).spans.map { block.text.substring(it.start, it.end) to it.format }

  @Test
  fun paragraphsKeepTheirFormattingAndLinks() {
    val block = parseArticleHtml(
      """<p>A <strong>bold</strong> and <em>quiet</em> <a href="https://example.com/a?b=1&amp;c=2">link</a>.</p>"""
    ).single()

    assertEquals("A bold and quiet link.", (block as BodyBlock.Text).text)
    assertEquals(
      listOf(
        "bold" to Format.Bold,
        "quiet" to Format.Italic,
        "link" to Format.Link("https://example.com/a?b=1&c=2"),
      ),
      formats(block),
    )
  }

  @Test
  fun whitespaceCollapsesAndLineBreaksStay() {
    assertEquals(listOf("one two", "three\nfour"), texts("<p> one\n   two </p>\n\n <p>three <br/> four</p>"))
  }

  @Test
  fun liveBlogBlocksBecomeTimeHeadingAndText() {
    val blocks = parseArticleHtml(
      """
      <div class="block"> <p class="block-time"><time>2.50pm <span>GMT</span></time> </p>
      <h2 class="block-title">What happened</h2> <div class="block-elements"> <p>Details.</p> </div></div>
      """
    ).map { it as BodyBlock.Text }

    assertEquals(listOf("2.50pm GMT", "What happened", "Details."), blocks.map { it.text })
    assertEquals(listOf(Style.PARAGRAPH, Style.HEADING, Style.PARAGRAPH), blocks.map { it.style })
  }

  @Test
  fun listsGetMarkersAndQuotesAStyle() {
    assertEquals(listOf("•  a", "b", "1. x", "2. y"), texts("<ul><li><p>a</p><p>b</p></li></ul><ol><li>x</li><li>y</li></ol>"))
    assertEquals(Style.QUOTE, (parseArticleHtml("<blockquote><p>q</p></blockquote>").single() as BodyBlock.Text).style)
  }

  @Test
  fun formattingInAListItemIsShiftedPastTheMarker() {
    assertEquals(listOf("a" to Format.Bold), formats(parseArticleHtml("<ul><li><b>a</b> b</li></ul>").single()))
  }

  @Test
  fun figureIsAnImageFollowedByItsCaption() {
    val blocks = parseArticleHtml(
      """<figure><img src="https://media.guim.co.uk/1.jpg" alt="A dog"/><figcaption>Rex</figcaption></figure>"""
    )

    assertEquals(BodyBlock.Image("https://media.guim.co.uk/1.jpg", "A dog"), blocks[0])
    assertEquals(BodyBlock.Text(Style.CAPTION, "Rex"), blocks[1])
  }

  @Test
  fun scriptsStylesAndFramesLeaveNothingBehind() {
    assertEquals(
      listOf("before", "after"),
      texts("<p>before</p><script>alert('<p>x</p>')</script><style>p{}</style><iframe src='https://e.com'>f</iframe><p>after</p>"),
    )
    assertTrue(parseArticleHtml("""<img src="http://insecure.example/x.jpg"/><img src="data:image/png;base64,AA"/>""").isEmpty())
  }

  @Test
  fun siteRelativeLinksPointAtTheGuardian() {
    val block = parseArticleHtml("""<p><a href="/world/2026/dec/21/story">x</a> <a href="#top">top</a></p>""").single()

    assertEquals(listOf("x" to Format.Link("https://www.theguardian.com/world/2026/dec/21/story")), formats(block))
  }

  @Test
  fun brokenMarkupStillYieldsItsText() {
    assertEquals(listOf("one", "two bold"), texts("<p>one<p>two <b>bold</p>"))
    assertEquals(listOf("no tags"), texts("no tags"))
    assertTrue(parseArticleHtml("").isEmpty())
  }
}
