package com.abhrp.today.ui.article.html

import com.abhrp.today.ui.article.html.BodyBlock.Format
import com.abhrp.today.ui.article.html.BodyBlock.Span
import com.abhrp.today.ui.article.html.BodyBlock.Style
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlHandler
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlParser

/**
 * Turns article HTML into blocks of plain data that Compose can draw. Only text, links and images
 * come through: nothing in the HTML is ever executed or loaded as a page, so scripts, styles and
 * embedded frames have no effect.
 */
internal fun parseArticleHtml(html: String): List<BodyBlock> {
  val handler = BodyHandler()
  KsoupHtmlParser(handler).apply {
    write(html)
    end()
  }
  return handler.finish()
}

private const val SITE = "https://www.theguardian.com"

/** Elements whose text is not meant to be read as part of the article. */
private val SKIPPED = setOf("script", "style", "iframe", "noscript", "svg", "head", "template", "object")

private val BLOCKS = setOf(
  "p", "div", "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li", "blockquote", "figure", "figcaption",
  "aside", "section", "article", "header", "footer", "table", "tr", "pre", "hr", "dl", "dt", "dd",
)

private class BodyHandler : KsoupHtmlHandler {
  private class OpenTag(val name: String, val format: Format?, var start: Int)
  private class OpenList(val ordered: Boolean, var count: Int = 0)

  private val blocks = mutableListOf<BodyBlock>()
  private val text = StringBuilder()
  private val spans = mutableListOf<Span>()
  private val open = mutableListOf<OpenTag>()
  private val lists = mutableListOf<OpenList>()
  private var marker: String? = null
  private var skipped = 0

  override fun onOpenTag(name: String, attributes: Map<String, String>, isImplied: Boolean) {
    if (name in SKIPPED) skipped++
    if (skipped > 0) return
    if (name in BLOCKS) flush()
    when (name) {
      "br" -> {
        trimEnd()
        if (text.isNotEmpty()) text.append('\n')
      }
      "img" -> image(attributes)
      "ul", "ol" -> lists += OpenList(ordered = name == "ol")
      "li" -> marker = lists.lastOrNull()?.let { if (it.ordered) "${++it.count}. " else null } ?: "•  "
      // Cells share a line; keep their text apart.
      "td", "th" -> onText(" ")
    }
    open += OpenTag(name, formatOf(name, attributes), text.length)
  }

  override fun onCloseTag(name: String, isImplied: Boolean) {
    if (name in SKIPPED && skipped > 0) {
      skipped--
      return
    }
    if (skipped > 0) return
    if (name in BLOCKS) flush()
    if (name == "ul" || name == "ol") lists.removeLastOrNull()
    if (name == "li") marker = null
    val index = open.indexOfLast { it.name == name }
    if (index >= 0) addSpan(open.removeAt(index))
  }

  override fun onText(text: String) {
    if (skipped > 0) return
    for (char in text) {
      // Collapse whitespace as a browser does; a non-breaking space is not whitespace here.
      if (char == ' ' || char == '\n' || char == '\t' || char == '\r') {
        if (this.text.isNotEmpty() && this.text.last() != ' ' && this.text.last() != '\n') this.text.append(' ')
      } else {
        this.text.append(char)
      }
    }
  }

  fun finish(): List<BodyBlock> {
    flush()
    return blocks
  }

  private fun formatOf(name: String, attributes: Map<String, String>): Format? = when (name) {
    "b", "strong" -> Format.Bold
    "i", "em", "cite" -> Format.Italic
    "a" -> attributes["href"]?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("#") }?.let { href ->
      Format.Link(
        when {
          href.startsWith("//") -> "https:$href"
          href.startsWith("/") -> SITE + href
          else -> href
        }
      )
    }
    else -> null
  }

  private fun image(attributes: Map<String, String>) {
    val url = attributes["src"]?.trim().orEmpty()
    if (!url.startsWith("https://")) return
    flush()
    blocks += BodyBlock.Image(url, attributes["alt"]?.trim()?.ifEmpty { null })
  }

  private fun trimEnd() {
    while (text.isNotEmpty() && (text.last() == ' ' || text.last() == '\n')) text.deleteAt(text.lastIndex)
  }

  private fun addSpan(tag: OpenTag) {
    val format = tag.format ?: return
    if (tag.start < text.length) spans += Span(tag.start, text.length, format)
  }

  /** Ends the current block. Formatting that is still open carries on in the next one. */
  private fun flush() {
    trimEnd()
    if (text.isNotEmpty()) {
      open.forEach(::addSpan)
      val prefix = marker.orEmpty()
      if (marker != null) marker = "" // later paragraphs of the same item get no marker of their own
      blocks += BodyBlock.Text(
        style = style(),
        text = prefix + text,
        // Trimming may have shortened the text after a span was closed.
        spans = spans.filter { it.start < text.length }
          .map { Span(it.start + prefix.length, minOf(it.end, text.length) + prefix.length, it.format) },
      )
    }
    text.clear()
    spans.clear()
    open.forEach { it.start = 0 }
  }

  private fun style(): Style {
    val names = open.map { it.name }
    return when {
      names.any { it.length == 2 && it[0] == 'h' && it[1].isDigit() } -> Style.HEADING
      "figcaption" in names -> Style.CAPTION
      "li" in names -> Style.LIST_ITEM
      "blockquote" in names -> Style.QUOTE
      else -> Style.PARAGRAPH
    }
  }
}
