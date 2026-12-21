package com.abhrp.today.remote.config

import com.abhrp.today.common.entities.ResultState
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class NetworkInteractorCancellationTest {

  @Test
  fun cancellingCallerDoesNotProduceErrorResult() = runTest {
    // Request never completes, like a slow network.
    val client = HttpClient(MockEngine { awaitCancellation() })
    val interactor = NetworkInteractor(client, ResponseProcessor())
    var result: ResultState<String>? = null

    val job = launch { result = interactor.executeGET<String>("news") }
    testScheduler.advanceUntilIdle()
    job.cancel()
    job.join()

    assertTrue(job.isCancelled)
    // Before the fix the CancellationException was caught and turned into ResultState.Error.
    assertNull(result)
  }
}
