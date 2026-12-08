package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.edit.FakeOtpDb
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import by.overpas.mauth.feature.edit.account.EditAccountStore.StoredAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class LoadAccountHandlerTest {

    private val otpDb = FakeOtpDb(
        listOf(
            OtpInfo(
                id = "github-id",
                name = "octocat",
                issuer = "GitHub",
                note = "work",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(1, 2, 3)),
                    period = 30.seconds,
                ),
            ),
            OtpInfo(
                id = "gitlab-id",
                name = null,
                issuer = null,
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(byteArrayOf(4, 5, 6)),
                    period = 30.seconds,
                ),
            ),
        ),
    )
    private val stateFlow = MutableStateFlow(State(accountId = "github-id"))
    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = LoadAccountHandler(otpDb)

    @Test
    fun `the stored values of the account are dispatched`() =
        with(scope) {
            val expected = Message.Loaded(
                StoredAccount(name = "octocat", issuer = "GitHub", note = "work"),
            )

            sut.runWith(Action.Load)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `missing values are loaded as empty text`() =
        with(scope) {
            stateFlow.value = State(accountId = "gitlab-id")
            val expected = Message.Loaded(StoredAccount(name = "", issuer = "", note = ""))

            sut.runWith(Action.Load)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `the input is checked after the load`() =
        with(scope) {
            val expected = listOf<Action>(Action.CheckInput)

            sut.runWith(Action.Load)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `an unknown account navigates back`() =
        with(scope) {
            stateFlow.value = State(accountId = "unknown-id")
            val expected = listOf<Label>(Label.NavigateBack)

            sut.runWith(Action.Load)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
