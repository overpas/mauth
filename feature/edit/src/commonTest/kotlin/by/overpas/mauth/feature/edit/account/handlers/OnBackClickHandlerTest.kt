package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnBackClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(accountId = "github-id")),
        context = testDispatcher,
    )
    private val sut = OnBackClickHandler()

    @Test
    fun `navigation back is published`() =
        with(scope) {
            sut.runWith(Intent.OnBackClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(publishedLabels, Label.NavigateBack)
        }
}
