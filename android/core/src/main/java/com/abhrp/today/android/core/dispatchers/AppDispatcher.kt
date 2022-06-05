package com.abhrp.today.android.core.dispatchers

import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers


class AppDispatcher @Inject constructor() {
  fun io(): CoroutineDispatcher = Dispatchers.IO
  fun main(): CoroutineDispatcher = Dispatchers.Main
  fun default(): CoroutineDispatcher = Dispatchers.Default
  fun unconfined(): CoroutineDispatcher = Dispatchers.Unconfined
}