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
import kotlin.test.assertEquals

class ComputeOtpHandlerTest {

    private val firstConfig = HotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        counter = 42L,
    )
    private val secondConfig = firstConfig.copy(counter = 43L)
    private val firstEntry = OtpInfo(
        id = "first-id",
        name = "first-name",
        issuer = "first-issuer",
        config = firstConfig,
    )
    private val secondEntry = OtpInfo(
        id = "second-id",
        name = "second-name",
        issuer = "second-issuer",
        config = secondConfig,
    )
    private val otpDb = FakeOtpDb(
        entries = listOf(firstEntry, secondEntry),
    )
    private val otpGenerator = FakeOtpGenerator(
        otps = mapOf(
            firstConfig to "111111",
            secondConfig to "222222",
        ),
    )
    private val stateFlow = MutableStateFlow(State(emptyList()))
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
    fun `Message OtpsUpdated dispatched with a code per entry`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.OtpsUpdated(
                listOf(
                    OtpItem(id = "first-id", code = "111111"),
                    OtpItem(id = "second-id", code = "222222"),
                ),
            )

            sut.runWith(Action.ComputeOtp)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message OtpsUpdated dispatched with no codes for an empty database`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.update(emptyList())
            val expected = Message.OtpsUpdated(emptyList())

            sut.runWith(Action.ComputeOtp)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `codes of a new database emission replace the previous ones`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.OtpsUpdated(listOf(OtpItem(id = "second-id", code = "222222")))

            sut.runWith(Action.ComputeOtp)
            testDispatcher.scheduler.runCurrent()
            otpDb.update(listOf(secondEntry))
            testDispatcher.scheduler.runCurrent()
            val actual = dispatchedMessages.last()

            assertEquals(expected, actual)
        }
}
