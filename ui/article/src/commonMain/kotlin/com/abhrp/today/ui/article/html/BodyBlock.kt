package com.abhrp.today.ui.article.html

/** One vertical piece of an article body, in reading order. */
internal sealed interface BodyBlock {
  data class Text(
    val style: Style,
    val text: String,
    val spans: List<Span> = emptyList(),
  ) : BodyBlock

  data class Image(val url: String, val description: String?) : BodyBlock

  enum class Style { PARAGRAPH, HEADING, LIST_ITEM, QUOTE, CAPTION }

  /** Formatting of [start, end) in [Text.text]. */
  data class Span(val start: Int, val end: Int, val format: Format)

  sealed interface Format {
    data object Bold : Format
    data object Italic : Format
    data class Link(val url: String) : Format
  }
}
