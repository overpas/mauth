package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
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
import kotlin.time.Duration.Companion.seconds

class OnNextCodeClickHandlerTest {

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
    private val totpEntry = OtpInfo(
        id = "totp-id",
        name = "ana",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val otpDb = FakeOtpDb(entries = listOf(hotpEntry, totpEntry))
    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "hotp-id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnNextCodeClickHandler(otpDb = otpDb)

    @Test
    fun `the counter of the account goes up by one`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = listOf(
                    hotpEntry.copy(
                        config = HotpConfig(
                            hashingAlgorithm = HashingAlgorithm.SHA1,
                            digits = 6,
                            secret = Secret("Hello, world!".encodeToByteArray()),
                            counter = 13L,
                        ),
                    ),
                    totpEntry,
                )

                sut.runWith(Intent.OnNextCodeClick)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun `Message MenuClosed dispatched on OnNextCodeClick Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnNextCodeClick)

            assertContains(dispatchedMessages, Message.MenuClosed)
        }

    @Test
    fun `a time based account keeps its entry`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                stateFlow.value = State(menuAccountId = "totp-id")
                val expected = listOf(hotpEntry, totpEntry)

                sut.runWith(Intent.OnNextCodeClick)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }
}
