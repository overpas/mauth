package by.overpas.mauth.feature.accounts.list.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.FakeSecureClipboard
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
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
    private val stateFlow = MutableStateFlow(State(items = listOf(account)))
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
    fun `the copied notification is published when the platform shows no confirmation`() =
        with(testSafeCoroutineExecutorScope) {
            val sut = OnAccountClickHandler(
                secureClipboard = FakeSecureClipboard(hasSystemConfirmation = false),
            )
            val expected = Label.Notify(AccountsNotification.CodeCopied(title = "GitHub"))

            sut.runWith(Intent.OnAccountClick(accountId = "id"))

            assertContains(publishedLabels, expected)
        }

    @Test
    fun `no notification is published when the platform shows its own confirmation`() =
        with(testSafeCoroutineExecutorScope) {
            val sut = OnAccountClickHandler(
                secureClipboard = FakeSecureClipboard(hasSystemConfirmation = true),
            )
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnAccountClick(accountId = "id"))
            val actual = publishedLabels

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
