package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ExpireNotificationHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = ExpireNotificationHandler()

    @Test
    fun `the notification expires after two seconds`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = Message.NotificationExpired(notificationId = 7L)

                sut.runWith(Action.Expire(notificationId = 7L))
                testScheduler.advanceTimeBy(2_001L)
                testScheduler.runCurrent()

                assertContains(dispatchedMessages, expected)
            }
        }

    @Test
    fun `the notification stays before two seconds pass`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = emptyList<Message>()

                sut.runWith(Action.Expire(notificationId = 7L))
                testScheduler.advanceTimeBy(1_999L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }
}
