package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.FakeAccountResults
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveAccountResultsHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val accountResults = FakeAccountResults()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )
    private val sut = ObserveAccountResultsHandler(accountResults)

    @Test
    fun `an added account result is forwarded as the added notification`() =
        runTest(testDispatcher) {
            val expected = listOf(Action.Show(AccountsNotification.AccountAdded("github-id")))

            with(scope) { sut.runWith(Action.ObserveResults) }
            runCurrent()
            accountResults.post(AccountResult.Added("github-id"))
            runCurrent()
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `an edited account result shows changes saved`() =
        runTest(testDispatcher) {
            val expected = listOf(Action.Show(AccountsNotification.ChangesSaved("github-id")))

            with(scope) { sut.runWith(Action.ObserveResults) }
            runCurrent()
            accountResults.post(AccountResult.Edited("github-id"))
            runCurrent()
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `an imported accounts result is forwarded as the imported notification`() =
        runTest(testDispatcher) {
            val expected = listOf(Action.Show(AccountsNotification.AccountsImported(22)))

            with(scope) { sut.runWith(Action.ObserveResults) }
            runCurrent()
            accountResults.post(AccountResult.Imported(22))
            runCurrent()
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
