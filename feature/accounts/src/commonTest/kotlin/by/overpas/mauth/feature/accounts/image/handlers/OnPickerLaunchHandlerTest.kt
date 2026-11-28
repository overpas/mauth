package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Intent
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnPickerLaunchHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isPickerRequested = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnPickerLaunchHandler()

    @Test
    fun `picker launch is reported to the state`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.PickerLaunched)

            sut.runWith(Intent.OnPickerLaunch)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
