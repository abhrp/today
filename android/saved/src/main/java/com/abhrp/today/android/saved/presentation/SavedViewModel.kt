package com.abhrp.today.android.saved.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhrp.today.android.core.resource.ViewState
import com.abhrp.today.common.logging.AppLogger
import com.abhrp.today.domain.model.SavedArticle
import com.abhrp.today.domain.result.DomainError
import com.abhrp.today.domain.usecase.ObserveSavedArticlesUseCase
import com.abhrp.today.domain.usecase.RemoveSavedArticleUseCase
import com.abhrp.today.domain.usecase.SaveArticleUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(
  observeSavedArticles: ObserveSavedArticlesUseCase,
  private val saveArticle: SaveArticleUseCase,
  private val removeSavedArticle: RemoveSavedArticleUseCase,
) : ViewModel() {

  /** Saved articles, newest save first; follows saves and removals made anywhere in the app. */
  val state: StateFlow<ViewState<List<SavedArticle>>> = observeSavedArticles()
    .map<List<SavedArticle>, ViewState<List<SavedArticle>>> { ViewState.Success(it) }
    .catch { e ->
      AppLogger.e("Failed to load saved articles", e)
      emit(ViewState.Error(DomainError.Unknown))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ViewState.Loading)

  fun remove(saved: SavedArticle) = write { removeSavedArticle(saved.article.id) }

  /** Saves the article again with its original time, so it returns to the same place. */
  fun undoRemove(saved: SavedArticle) = write { saveArticle(saved.article.id, saved.savedAt) }

  private fun write(block: suspend () -> Unit) {
    viewModelScope.launch {
      try {
        block()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        // The list shows what is stored, so a failed write shows up as no change.
        AppLogger.e("Failed to update saved articles", e)
      }
    }
  }

  private companion object {
    /** Keeps the query alive across a configuration change. */
    const val STOP_TIMEOUT_MS = 5_000L
  }
}
