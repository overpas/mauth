package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountItem
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.AccountsStore.Toast
import by.overpas.mauth.feature.accounts.AccountsToast
import by.overpas.mauth.feature.accounts.FakeSecureClipboard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnAccountClickHandlerTest {

    private val account = AccountItem(
        id = "id",
        issuer = "GitHub",
        name = "octocat@example.com",
        code = "482913",
        kind = AccountItem.Kind.Hotp(counter = 12L),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(items = listOf(account), lastToastId = 4L))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )

    @Test
    fun `the plain code is copied`() =
        with(testSafeCoroutineExecutorScope) {
            val clipboard = FakeSecureClipboard(hasSystemConfirmation = false)
            val sut = OnAccountClickHandler(secureClipboard = clipboard)
            val expected = listOf("482913")

            sut.runWith(Intent.OnAccountClick(accountId = "id"))
            val actual = clipboard.copied

            assertEquals(expected, actual)
        }

    @Test
    fun `the copied toast is shown when the platform shows no confirmation`() =
        with(testSafeCoroutineExecutorScope) {
            val sut = OnAccountClickHandler(secureClipboard = FakeSecureClipboard(hasSystemConfirmation = false))
            val expected = Message.ToastShown(Toast(id = 5L, message = AccountsToast.CodeCopied(title = "GitHub")))

            sut.runWith(Intent.OnAccountClick(accountId = "id"))

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `the toast is scheduled to hide`() =
        with(testSafeCoroutineExecutorScope) {
            val sut = OnAccountClickHandler(secureClipboard = FakeSecureClipboard(hasSystemConfirmation = false))
            val expected = Action.HideToast(toastId = 5L)

            sut.runWith(Intent.OnAccountClick(accountId = "id"))

            assertContains(forwardedActions, expected)
        }

    @Test
    fun `no toast is shown when the platform shows its own confirmation`() =
        with(testSafeCoroutineExecutorScope) {
            val sut = OnAccountClickHandler(secureClipboard = FakeSecureClipboard(hasSystemConfirmation = true))
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnAccountClick(accountId = "id"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is copied for an unknown account`() =
        with(testSafeCoroutineExecutorScope) {
            val clipboard = FakeSecureClipboard(hasSystemConfirmation = false)
            val sut = OnAccountClickHandler(secureClipboard = clipboard)
            val expected = emptyList<String>()

            sut.runWith(Intent.OnAccountClick(accountId = "unknown"))
            val actual = clipboard.copied

            assertEquals(expected, actual)
        }
}
