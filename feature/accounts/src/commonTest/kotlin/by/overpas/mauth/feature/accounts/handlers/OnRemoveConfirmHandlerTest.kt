package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.FakeOtpDb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnRemoveConfirmHandlerTest {

    private val removedEntry = OtpInfo(
        id = "removed-id",
        name = "removed-name",
        issuer = "removed-issuer",
        config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            counter = 42L,
        ),
    )
    private val keptEntry = OtpInfo(
        id = "kept-id",
        name = "kept-name",
        issuer = "kept-issuer",
        config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            counter = 43L,
        ),
    )
    private val otpDb = FakeOtpDb(entries = listOf(removedEntry, keptEntry))
    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(confirmationAccountId = "removed-id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnRemoveConfirmHandler(otpDb = otpDb)

    @Test
    fun `the confirmed account is removed`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = listOf(keptEntry)

                sut.runWith(Intent.OnRemoveConfirm)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun `Message ConfirmationClosed dispatched on OnRemoveConfirm Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnRemoveConfirm)

            assertContains(dispatchedMessages, Message.ConfirmationClosed)
        }

    @Test
    fun `no account is removed when no confirmation is shown`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                stateFlow.value = State(confirmationAccountId = null)
                val expected = listOf(removedEntry, keptEntry)

                sut.runWith(Intent.OnRemoveConfirm)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }
}
