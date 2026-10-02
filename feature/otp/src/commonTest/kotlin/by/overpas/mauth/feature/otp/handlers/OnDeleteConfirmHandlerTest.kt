package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import by.overpas.mauth.feature.otp.FakeOtpDb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnDeleteConfirmHandlerTest {

    private val deletedEntry = OtpInfo(
        id = "deleted-id",
        name = "deleted-name",
        issuer = "deleted-issuer",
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
    private val otpDb = FakeOtpDb(
        entries = listOf(deletedEntry, keptEntry),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow<State>(State.Confirmation(otpId = "deleted-id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )

    private val sut = OnDeleteConfirmHandler(
        otpDb = otpDb,
    )

    @Test
    fun `confirmed otp entry deleted`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = listOf(keptEntry)

                sut.runWith(Intent.OnDeleteConfirm)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }

    @Test
    fun `Message Closed dispatched on OnDeleteConfirm Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnDeleteConfirm)

            assertContains(dispatchedMessages, Message.Closed)
        }

    @Test
    fun `no otp entry deleted when no confirmation is shown`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                stateFlow.value = State.Idle
                val expected = listOf(deletedEntry, keptEntry)

                sut.runWith(Intent.OnDeleteConfirm)
                testScheduler.runCurrent()
                val actual = otpDb.getAll()

                assertEquals(expected, actual)
            }
        }
}
