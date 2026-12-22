package com.abhrp.today.ui.core.utils

import androidx.compose.runtime.Composable
import com.abhrp.today.common.utils.AppDateFormatter
import com.abhrp.today.ui.core.resources.Res
import com.abhrp.today.ui.core.resources.day_ago
import com.abhrp.today.ui.core.resources.hours_ago
import com.abhrp.today.ui.core.resources.mins_ago
import com.abhrp.today.ui.core.resources.seconds_ago
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun elapsedTime(instant: Instant): String =
  when (val elapsed = elapsed(Clock.System.now() - instant)) {
    is Elapsed.Count -> pluralStringResource(elapsed.unit, elapsed.count, elapsed.count)
    Elapsed.OneDay -> stringResource(Res.string.day_ago)
    Elapsed.Older -> AppDateFormatter.getFormattedDate(instant)
  }

internal sealed interface Elapsed {
  data class Count(val unit: PluralStringResource, val count: Int) : Elapsed
  data object OneDay : Elapsed
  /** Shown as a date. */
  data object Older : Elapsed
}

/** Largest whole unit in [duration]. A server clock slightly ahead of ours counts as just now. */
internal fun elapsed(duration: Duration): Elapsed {
  val past = duration.coerceAtLeast(Duration.ZERO)
  return when {
    past.inWholeDays > 1 -> Elapsed.Older
    past.inWholeDays == 1L -> Elapsed.OneDay
    past.inWholeHours > 0 -> Elapsed.Count(Res.plurals.hours_ago, past.inWholeHours.toInt())
    past.inWholeMinutes > 0 -> Elapsed.Count(Res.plurals.mins_ago, past.inWholeMinutes.toInt())
    else -> Elapsed.Count(Res.plurals.seconds_ago, past.inWholeSeconds.toInt())
  }
}
