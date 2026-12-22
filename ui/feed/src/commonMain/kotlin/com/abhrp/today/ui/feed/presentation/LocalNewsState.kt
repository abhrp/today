package com.abhrp.today.ui.feed.presentation

import com.abhrp.today.domain.model.LocalNews

internal sealed interface LocalNewsState {
  /** Turned off, or on but without stories to show. */
  data object Hidden : LocalNewsState

  /** The reader has not decided yet. */
  data object Offered : LocalNewsState

  /** The reader has just turned it on. */
  data object Loading : LocalNewsState

  /** It did not work right after the reader turned it on; later failures are not worth a message. */
  data object Unavailable : LocalNewsState

  data class Shown(val news: LocalNews) : LocalNewsState
}
