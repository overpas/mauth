package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.feature.edit.FakeOtpDb
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.EditAccountFields
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnSaveClickHandlerTest {

    private val hotpConfig = HotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA256,
        digits = 8,
        secret = Secret(byteArrayOf(1, 2, 3)),
        counter = 7L,
    )
    private val otpDb = FakeOtpDb(
        listOf(
            OtpInfo(
                id = "github-id",
                name = "octocat",
                issuer = "GitHub",
                note = "work",
                usageCount = 3L,
                config = hotpConfig,
            ),
        ),
    )
    private val stateFlow = MutableStateFlow(
        State(
            accountId = "github-id",
            name = "octo",
            issuer = "GitHub Inc",
            note = "home",
            stored = EditAccountFields(name = "octocat", issuer = "GitHub", note = "work"),
            isSaveEnabled = true,
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnSaveClickHandler(otpDb)

    @Test
    fun `save keeps the secret and the code settings`() =
        with(scope) {
            val expected = hotpConfig

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().config

            assertEquals(expected, actual)
        }

    @Test
    fun `save writes the account read at the save`() =
        with(scope) {
            val expected = OtpInfo(
                id = "github-id",
                name = "octo",
                issuer = "GitHub Inc",
                note = "home",
                usageCount = 3L,
                config = hotpConfig,
            )

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single()

            assertEquals(expected, actual)
        }

    @Test
    fun `a cleared issuer is saved as no issuer`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(issuer = "  ")

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().issuer

            assertEquals(null, actual)
        }

    @Test
    fun `a cleared note is saved as no note`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(note = "")

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().note

            assertEquals(null, actual)
        }

    @Test
    fun `the saved label is published with the account id`() =
        with(scope) {
            val expected = Label.Saved("github-id")

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(publishedLabels, expected)
        }

    @Test
    fun `save of a removed account closes with no result`() =
        with(scope) {
            otpDb.removeAll()
            val expected = listOf<Label>(Label.NavigateBack)

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `a store failure dispatches SaveFailed`() =
        with(scope) {
            otpDb.rejectUpdates()
            val expected = Message.SaveFailed

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a store failure publishes no label`() =
        with(scope) {
            otpDb.rejectUpdates()
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `nothing is saved when Save is not enabled`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(isSaveEnabled = false)
            val expected = otpDb.otpInfos.toList() to emptyList<Label>()

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.toList() to publishedLabels

            assertEquals(expected, actual)
        }
}
