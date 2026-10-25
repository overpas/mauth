package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.GoogleMigrationAccount
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnStopScanningWithCodesHandlerTest {

    private val account = GoogleMigrationAccount.Unsupported(name = "alice", issuer = "Alpha")
    private val readState = State(batchId = 1, batchSize = 3, batches = mapOf(0 to listOf(account)))
    private val shownState = readState.copy(isMissingCodesShown = true)
    private val readScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(readState),
            context = StandardTestDispatcher(),
        )
    private val shownScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(shownState),
            context = StandardTestDispatcher(),
        )
    private val completeScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(readState.copy(batchSize = 1)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnStopScanningHandler()

    @Test
    fun `missing codes sheet shows when codes are missing`() =
        with(readScope) {
            val expected = listOf(Message.MissingCodesShown)

            sut.runWith(Intent.OnStopScanning)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner stays open when codes are missing`() =
        with(readScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnStopScanning)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `missing codes sheet hides on a second stop`() =
        with(shownScope) {
            val expected = listOf(Message.MissingCodesHidden)

            sut.runWith(Intent.OnStopScanning)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `review is prepared when every code is read`() =
        with(completeScope) {
            val expected = listOf(Action.PrepareReview)

            sut.runWith(Intent.OnStopScanning)
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `missing codes sheet stays hidden when every code is read`() =
        with(completeScope) {
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnStopScanning)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
