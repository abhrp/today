package com.abhrp.today.ui.article.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.abhrp.today.ui.article.html.BodyBlock
import com.abhrp.today.ui.article.html.BodyBlock.Format
import com.abhrp.today.ui.article.html.BodyBlock.Style
import com.abhrp.today.ui.core.views.NetworkImage

/** Adds the article body to a lazy list, so a long live blog only lays out what is on screen. */
internal fun LazyListScope.articleBody(blocks: List<BodyBlock>, onLink: (String) -> Unit) {
  items(blocks) { block ->
    when (block) {
      is BodyBlock.Image -> NetworkImage(
        url = block.url,
        contentDescription = block.description,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      )
      is BodyBlock.Text -> BodyText(block, onLink)
    }
  }
}

@Composable
private fun BodyText(block: BodyBlock.Text, onLink: (String) -> Unit) {
  val linkColor = MaterialTheme.colors.primary
  val text = remember(block, linkColor, onLink) { block.annotated(linkColor, onLink) }
  val body = MaterialTheme.typography.body1.copy(
    color = MaterialTheme.colors.onBackground,
    fontSize = 18.sp,
    lineHeight = 1.45.em,
    letterSpacing = 0.25.sp,
  )
  val modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp)
  when (block.style) {
    Style.PARAGRAPH -> Text(text = text, style = body, modifier = modifier)
    Style.HEADING -> Text(
      text = text,
      style = body.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
      modifier = modifier.semantics { heading() },
    )
    Style.LIST_ITEM -> Text(text = text, style = body, modifier = modifier.padding(start = 12.dp))
    Style.QUOTE -> Quote(text, body, modifier)
    Style.CAPTION -> Text(
      text = text,
      style = MaterialTheme.typography.caption,
      color = MaterialTheme.colors.onBackground.copy(alpha = 0.8f),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun Quote(text: AnnotatedString, style: TextStyle, modifier: Modifier) {
  Row(modifier = modifier.height(IntrinsicSize.Min)) {
    Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(MaterialTheme.colors.primary))
    Text(text = text, style = style.copy(fontStyle = FontStyle.Italic), modifier = Modifier.padding(start = 12.dp))
  }
}

private fun BodyBlock.Text.annotated(linkColor: Color, onLink: (String) -> Unit) = buildAnnotatedString {
  append(text)
  spans.forEach { span ->
    when (val format = span.format) {
      Format.Bold -> addStyle(SpanStyle(fontWeight = FontWeight.Bold), span.start, span.end)
      Format.Italic -> addStyle(SpanStyle(fontStyle = FontStyle.Italic), span.start, span.end)
      is Format.Link -> addLink(
        LinkAnnotation.Clickable(
          tag = format.url,
          styles = TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)),
          linkInteractionListener = { onLink(format.url) },
        ),
        span.start,
        span.end,
      )
    }
  }
}
