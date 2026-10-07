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
import kotlin.test.assertEquals

class OnNextCodeClickHandlerFailureTest {

    private val hotpEntry = OtpInfo(
        id = "hotp-id",
        name = "ana",
        issuer = "Office VPN",
        config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            counter = 12L,
        ),
    )
    private val otpDb = FakeOtpDb(entries = listOf(hotpEntry), isUpdateFailing = true)
    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "hotp-id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnNextCodeClickHandler(otpDb = otpDb)

    @Test
    fun `the menu closes when saving the counter fails`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = listOf(Message.MenuClosed)

                sut.runWith(Intent.OnNextCodeClick)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }
}
