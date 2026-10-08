package by.overpas.mauth.feature.accounts.list.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.accounts.FakeOtpDb
import by.overpas.mauth.feature.accounts.FakeOtpGenerator
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.list.AccountItemMapper
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class LoadAccountsHandlerTest {

    private val totpConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        period = 30.seconds,
    )
    private val hotpConfig = HotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        counter = 12L,
    )
    private val totpEntry = OtpInfo(
        id = "totp-id",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = totpConfig,
    )
    private val hotpEntry = OtpInfo(
        id = "hotp-id",
        name = "ana",
        issuer = "Office VPN",
        config = hotpConfig,
    )
    private val otpDb = FakeOtpDb(entries = listOf(totpEntry, hotpEntry))
    private val otpGenerator = FakeOtpGenerator(
        otps = mapOf(
            totpConfig to GeneratedOtp(code = "482913", secondsLeft = 18),
            hotpConfig to GeneratedOtp(code = "640285", secondsLeft = null),
        ),
    )
    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = LoadAccountsHandler(
        otpDb = otpDb,
        otpGenerator = otpGenerator,
        mapper = AccountItemMapper(),
    )

    @Test
    fun `Message AccountsUpdated dispatched with an item per entry`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.AccountsUpdated(
                listOf(
                    AccountItem(
                        id = "totp-id",
                        issuer = "GitHub",
                        name = "octocat@example.com",
                        code = "482913",
                        kind = AccountItem.Kind.Totp(secondsLeft = 18, periodSeconds = 30),
                    ),
                    AccountItem(
                        id = "hotp-id",
                        issuer = "Office VPN",
                        name = "ana",
                        code = "640285",
                        kind = AccountItem.Kind.Hotp(counter = 12L),
                    ),
                ),
            )

            sut.runWith(Action.Load)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message AccountsUpdated dispatched with no items for an empty database`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.replaceAll(emptyList())
            val expected = Message.AccountsUpdated(emptyList())

            sut.runWith(Action.Load)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `items of a new database emission replace the previous ones`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.AccountsUpdated(
                listOf(
                    AccountItem(
                        id = "hotp-id",
                        issuer = "Office VPN",
                        name = "ana",
                        code = "640285",
                        kind = AccountItem.Kind.Hotp(counter = 12L),
                    ),
                ),
            )

            sut.runWith(Action.Load)
            testDispatcher.scheduler.runCurrent()
            otpDb.replaceAll(listOf(hotpEntry))
            testDispatcher.scheduler.runCurrent()
            val actual = dispatchedMessages.last()

            assertEquals(expected, actual)
        }
}
