package by.overpas.mauth.core.account.result.handlers

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResultStore.Intent
import by.overpas.mauth.core.account.result.AccountResultStore.Label
import by.overpas.mauth.core.account.result.AccountResultStore.State
import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class PostResultHandlerTest {

    private val scope = TestSafeCoroutineExecutorScope<State, Nothing, Nothing, Label>(
        stateFlow = MutableStateFlow(State),
        context = StandardTestDispatcher(),
    )
    private val sut = PostResultHandler()

    @Test
    fun `an added account result is published`() {
        val expected = listOf(Label.Posted(AccountResult.Added("github-id")))

        with(scope) { sut.runWith(Intent.Post(AccountResult.Added("github-id"))) }
        val actual = scope.publishedLabels

        assertEquals(expected, actual)
    }

    @Test
    fun `an imported accounts result is published`() {
        val expected = listOf(Label.Posted(AccountResult.Imported(22)))

        with(scope) { sut.runWith(Intent.Post(AccountResult.Imported(22))) }
        val actual = scope.publishedLabels

        assertEquals(expected, actual)
    }
}
