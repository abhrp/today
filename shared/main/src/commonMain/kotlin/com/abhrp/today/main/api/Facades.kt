package com.abhrp.today.main.api

import com.abhrp.today.common.links.LinkPolicy
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.result.Outcome
import com.abhrp.today.domain.usecase.GetArticleUseCase
import com.abhrp.today.domain.usecase.GetFeedItemUseCase
import com.abhrp.today.domain.usecase.GetNewsUseCase
import com.abhrp.today.domain.usecase.ObserveArticleSavedUseCase
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

// The iOS app's view of the shared code. Kotlin/Native crashes the app if a suspend function
// throws anything its @Throws does not list, so every call is funnelled through [guarded].

/** Stops a watch started by one of the watch functions. */
interface Watch {
  fun cancel()
}

class FeedSource internal constructor(private val getNews: GetNewsUseCase) {
  @Throws(AppError::class, CancellationException::class)
  suspend fun page(pageNo: Int): HeadlinePage = guarded("Failed to load feed page $pageNo") {
    when (val result = getNews(pageNo)) {
      is Outcome.Success -> HeadlinePage(result.value.pageNo, result.value.items.map { it.toHeadline() })
      is Outcome.Failure -> throw result.error.toAppError()
    }
  }
}

class ArticleReader internal constructor(
  private val getArticle: GetArticleUseCase,
  private val getFeedItem: GetFeedItemUseCase,
) {
  /**
   * Prefers [articleId]. Otherwise looks up the feed item, which may be gone if the feed was
   * refreshed; then, like a missing id, it fails with NOT_FOUND. Same rules as Android.
   */
  @Throws(AppError::class, CancellationException::class)
  suspend fun article(itemId: String?, articleId: String?): ArticleDetails = guarded("Failed to load article") {
    val id = articleId?.takeIf { it.isNotBlank() }
      ?: itemId?.takeIf { it.isNotBlank() }?.let { getFeedItem(it)?.articleId }
      ?: throw DomainError.NotFound.toAppError()
    when (val result = getArticle(id)) {
      is Outcome.Success -> result.value.toDetails()
      is Outcome.Failure -> throw result.error.toAppError()
    }
  }
}

class SavedArticles internal constructor(
  private val observeSaved: ObserveSavedArticlesUseCase,
  private val observeIsSaved: ObserveArticleSavedUseCase,
  private val saveArticle: SaveArticleUseCase,
  private val removeSavedArticle: RemoveSavedArticleUseCase,
  /** Callbacks run here; Main on iOS, so Swift can update UI state directly. */
  callbackDispatcher: CoroutineDispatcher = Dispatchers.Main,
) {
  private val scope = CoroutineScope(SupervisorJob() + callbackDispatcher)

  /** Calls [onEach] with the saved list, newest save first, now and after every change. */
  fun watchAll(onEach: (List<SavedHeadline>) -> Unit): Watch =
    watch(observeSaved(), "saved articles") { list -> onEach(list.map { it.toSavedHeadline() }) }

  /** Calls [onEach] with whether [articleId] is saved, now and whenever that changes. */
  fun watchIsSaved(articleId: String, onEach: (Boolean) -> Unit): Watch =
    watch(observeIsSaved(articleId), "saved state", onEach)

  @Throws(AppError::class, CancellationException::class)
  suspend fun save(articleId: String) = guarded("Failed to save article") { saveArticle(articleId) }

  @Throws(AppError::class, CancellationException::class)
  suspend fun remove(articleId: String) = guarded("Failed to remove saved article") { removeSavedArticle(articleId) }

  /** Undoes a removal: saves [item] again with its original time, so it keeps its place. */
  @Throws(AppError::class, CancellationException::class)
  suspend fun restore(item: SavedHeadline) = guarded("Failed to restore saved article") {
    saveArticle(item.articleId, Instant.fromEpochMilliseconds(item.savedAtMillis))
  }

  private fun <T> watch(flow: Flow<T>, what: String, onEach: (T) -> Unit): Watch {
    val job = scope.launch {
      flow
        .catch { e -> AppLogger.e("Failed to watch $what", e) }
        .collect { onEach(it) }
    }
    return object : Watch {
      override fun cancel() = job.cancel()
    }
  }
}

/** Where a tapped link should open; [value] is the article id or the URL. */
data class LinkDestination(val kind: LinkKind, val value: String)

enum class LinkKind { ARTICLE, IN_APP_BROWSER, EXTERNAL }

class Links {
  fun destination(url: String): LinkDestination = when (val d = LinkPolicy.destinationFor(url)) {
    is LinkPolicy.Destination.Article -> LinkDestination(LinkKind.ARTICLE, d.articleId)
    is LinkPolicy.Destination.InAppBrowser -> LinkDestination(LinkKind.IN_APP_BROWSER, d.url)
    is LinkPolicy.Destination.External -> LinkDestination(LinkKind.EXTERNAL, d.url)
  }

  /** The in-app browser refuses anything else, as on Android. */
  fun isInAppBrowsable(url: String): Boolean = LinkPolicy.isInAppBrowsable(url)
}

private suspend fun <T> guarded(what: String, block: suspend () -> T): T = try {
  block()
} catch (e: CancellationException) {
  throw e
} catch (e: AppError) {
  throw e
} catch (e: Exception) {
  AppLogger.e(what, e)
  throw AppError(ErrorKind.UNKNOWN)
}
