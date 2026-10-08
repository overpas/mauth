package by.overpas.mauth.feature.accounts.list.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnAddClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnAddClickHandler()

    @Test
    fun `NavigateToAddManually Label is published on OnAddClick Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnAddClick)

            assertContains(publishedLabels, Label.NavigateToAddManually)
        }
}
