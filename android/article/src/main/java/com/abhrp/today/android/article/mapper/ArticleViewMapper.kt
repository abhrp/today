package com.abhrp.today.android.article.mapper

import androidx.core.text.HtmlCompat
import androidx.core.text.HtmlCompat.FROM_HTML_MODE_COMPACT
import com.abhrp.today.android.article.entities.ArticleView
import com.abhrp.today.android.core.mapper.ResourceMapper
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.common.utils.AppDateFormatter
import javax.inject.Inject

class ArticleViewMapper @Inject constructor() :
  ResourceMapper<ResultState<ArticleResponse>, ViewState<ArticleView>> {
  override suspend fun map(resource: ResultState<ArticleResponse>): ViewState<ArticleView> {
    val data = resource.data ?: return ViewState.Empty()
    val articleView =  ArticleView(
      headerImageUrl = data.imageUrl,
      headline = data.title,
      subtitle = getHtmlSpannable(data.subTitle),
      byline = data.byline,
      publishedDateTime = AppDateFormatter.getFormattedDate(data.date),
      lastModifiedDateTime = AppDateFormatter.getFormattedDate(data.lastModified),
      body = getHtmlSpannable(data.body),
      sectionName = data.sectionName,
    )
    return ViewState.Success(articleView)
  }

  private fun getHtmlSpannable(text: String) = HtmlCompat.fromHtml(text, FROM_HTML_MODE_COMPACT)
}