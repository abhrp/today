package com.abhrp.today.android.article.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconToggleButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import androidx.navigation.NavHostController
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.core.R
import com.abhrp.today.android.core.components.utils.elapsedTime
import com.abhrp.today.android.core.components.views.DateView
import com.abhrp.today.android.core.components.views.Divider
import com.abhrp.today.android.core.components.views.NewsThumbnailWithTag
import com.abhrp.today.android.core.links.LinkPolicy
import com.abhrp.today.android.core.links.openExternally
import com.abhrp.today.android.core.navigation.navigateToArticle
import com.abhrp.today.android.core.navigation.navigateToBrowser
import com.abhrp.today.common.logging.AppLogger
import com.ireward.htmlcompose.HtmlText

@Composable
fun ArticleLayout(
  navHostController: NavHostController,
  data: ArticleView,
  isSaved: Boolean,
  onToggleSaved: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Column(modifier = modifier
    .verticalScroll(rememberScrollState())
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      DateView(
        date = data.publishedDateTime,
        color = MaterialTheme.colors.onSurface,
        style = MaterialTheme.typography.subtitle2,
        textAlign = TextAlign.Start,
        modifier = Modifier
          .weight(1f)
          .padding(all = 6.dp)
      )
      SaveToggle(isSaved = isSaved, onToggle = onToggleSaved)
    }
    ArticleTitle(title = data.headline)
    ArticleImage(viewItem = data)
    ArticleByLine(byline = data.byline)
    DateView(
      date = stringResource(id = R.string.last_updated, elapsedTime(instant = data.lastModifiedDateTime)),
      color = MaterialTheme.colors.onSurface,
      textAlign = TextAlign.End,
      style = MaterialTheme.typography.subtitle2,
      modifier = Modifier.padding(all = 6.dp)
    )
    Divider(
      thickness = 2.dp,
      color = MaterialTheme.colors.secondary.copy(0.5f),
      modifier = Modifier
        .padding(top = 4.dp, bottom = 4.dp, start = 6.dp, end = 6.dp)
        .fillMaxWidth(0.5f)
        .align(Alignment.CenterHorizontally),
    )
    HtmlText(
      text = data.body,
      flags = HtmlCompat.FROM_HTML_MODE_LEGACY,
      linkClicked = {
        handleNavigation(navHostController = navHostController, context = context, link = it)
      },
      style = TextStyle(
        color = MaterialTheme.colors.onBackground,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        letterSpacing = 0.5.sp,
      ),
      modifier = Modifier
        .padding(
          top = 12.dp,
          start = 6.dp,
          end = 6.dp,
          bottom = 8.dp
        )
    )
  }
}

@Composable
fun ArticleImage(viewItem: ArticleView, modifier: Modifier = Modifier) {
  NewsThumbnailWithTag(
    imageUrl = viewItem.headerImageUrl,
    aspectRatio = 5f / 3f,
    imageShape = RoundedCornerShape(0.dp),
    showTag = true,
    tagValue = viewItem.sectionName,
    tagShape = RoundedCornerShape(
      topStart = 0.dp,
      topEnd = 0.dp,
      bottomStart = 8.dp,
      bottomEnd = 0.dp
    ),
    tagAlignment = Alignment.TopEnd,
    modifier = modifier,
  )
}

@Composable
fun ArticleTitle(title: String, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = title,
      style = MaterialTheme.typography.h5,
      textAlign = TextAlign.Start,
      color = MaterialTheme.colors.onBackground,
      modifier = modifier.padding(all = 6.dp)
    )
  }
}

@Composable
fun ArticleByLine(byline: String, modifier: Modifier = Modifier) {
  Row {
    Text(
      text = byline,
      style = MaterialTheme.typography.subtitle2,
      textAlign = TextAlign.Start,
      color = MaterialTheme.colors.onBackground,
      modifier = modifier.padding(all = 6.dp)
    )
  }
}

private fun handleNavigation(navHostController: NavHostController, context: Context, link: String) {
  when (val destination = LinkPolicy.destinationFor(link)) {
    is LinkPolicy.Destination.Article -> navHostController.navigateToArticle(articleId = destination.articleId)
    is LinkPolicy.Destination.InAppBrowser -> navHostController.navigateToBrowser(destination.url)
    is LinkPolicy.Destination.External -> context.openExternally(destination.url)
  }
}

@Composable
private fun SaveToggle(isSaved: Boolean, onToggle: () -> Unit) {
  IconToggleButton(checked = isSaved, onCheckedChange = { onToggle() }) {
    Icon(
      imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
      // Names the action, so screen readers say what a tap will do.
      contentDescription = stringResource(
        id = if (isSaved) R.string.remove_saved_article else R.string.save_article,
      ),
      tint = if (isSaved) MaterialTheme.colors.primary else MaterialTheme.colors.onBackground,
    )
  }
}
