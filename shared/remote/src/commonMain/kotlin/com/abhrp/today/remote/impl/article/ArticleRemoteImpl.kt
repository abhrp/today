package com.abhrp.today.remote.impl.article

import com.abhrp.today.common.entities.ResultState
import com.abhrp.today.common.entities.aritcle.ArticleResponse
import com.abhrp.today.data.store.article.ArticleRemote
import com.abhrp.today.remote.config.NetworkConstants
import com.abhrp.today.remote.config.NetworkInteractor

class ArticleRemoteImpl(private val networkInteractor: NetworkInteractor) : ArticleRemote {
  override suspend fun getArticle(id: String): ResultState<ArticleResponse> {
    return networkInteractor.executeGET(NetworkConstants.GET_ARTICLE_API + id)
  }
}