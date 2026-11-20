package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.syncStateLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class ObserveHandlerTest {

    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val status = SyncStatus(lastSync = now - 5.minutes, error = null)

    @Test
    fun `the time of the last sync is shown again each minute`() =
        runTest {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(status = status)),
                context = backgroundScope.coroutineContext,
            )
            val sut = ObserveHandler(syncStateLoader(now = now))
            val expected = listOf(Message.StatusChanged(status, LastSync.MinutesAgo(5)))

            with(scope) { sut.runWith(Action.Observe) }
            testScheduler.advanceTimeBy(1.minutes + 1.seconds)
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is shown again before a minute passes`() =
        runTest {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(status = status)),
                context = backgroundScope.coroutineContext,
            )
            val sut = ObserveHandler(syncStateLoader(now = now))
            val expected = emptyList<Message>()

            with(scope) { sut.runWith(Action.Observe) }
            testScheduler.advanceTimeBy(59.seconds)
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
