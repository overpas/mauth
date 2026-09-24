package by.overpas.mauth.feature.otp

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.feature.otp.OtpStore.Action
import by.overpas.mauth.feature.otp.OtpStore.Message
import by.overpas.mauth.feature.otp.OtpStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class ComputeOtpHandlerTest {

    private val otpDb = FakeOtpDb(
        entries = listOf(
            OtpInfo(
                id = "id",
                name = "name",
                issuer = "issuer",
                config = HotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret("Hello, world!".encodeToByteArray()),
                    counter = 42L,
                ),
            ),
        ),
    )
    private val otpGenerator = FakeOtpGenerator(
        otp = "123456",
    )
    private val stateFlow = MutableStateFlow(State(""))
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )

    private val sut = ComputeOtpHandler(
        otpDb = otpDb,
        otpGenerator = otpGenerator,
    )

    @Test
    fun `Message OtpUpdated dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.OtpUpdated("123456")

            sut.runWith(Action.ComputeOtp)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
