package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.add.manual.AddManualStore
import by.overpas.mauth.feature.add.manual.FakeOtpDb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class OnSaveClickHandlerTest {

    private val otpDb = FakeOtpDb()
    private val idGenerator = IdGenerator {
        "test_id"
    }
    private val stateFlow = MutableStateFlow(
        AddManualStore.State(
            name = "name",
            issuer = "issuer",
            note = "note",
            secret = "JBSWY3DPFQQFO33SNRSCC",
            type = OtpType.TOTP,
            digits = 6,
            hashingAlgorithm = HashingAlgorithm.SHA1,
            period = 30.seconds,
            isSaveEnabled = true,
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<
            AddManualStore.State,
            AddManualStore.Message,
            AddManualStore.Action,
            AddManualStore.Label,
            >(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnSaveClickHandler(
        otpDb = otpDb,
        idGenerator = idGenerator,
    )

    @Test
    fun `OtpInfo is inserted into OtpDb`() =
        with(testSafeCoroutineExecutorScope) {
            val otpInfo = OtpInfo(
                id = "test_id",
                name = "name",
                issuer = "issuer",
                note = "note",
                config = TotpConfig(
                    hashingAlgorithm = HashingAlgorithm.SHA1,
                    digits = 6,
                    secret = Secret(
                        byteArrayOf(72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33),
                    ),
                    period = 30.seconds,
                ),
            )

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(otpDb.otpInfos, otpInfo)
        }

    @Test
    fun `OnSaved Label is published`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(publishedLabels, AddManualStore.Label.OnSaved)
        }

    @Test
    fun `lowercase spaced secret is inserted with the decoded key`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(secret = "jbswy3dpfqqfo33snrscc ")
            val expected = Secret(
                byteArrayOf(72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33),
            )

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().config.secret

            assertEquals(expected, actual)
        }

    @Test
    fun `empty issuer is inserted as no issuer`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(issuer = "")

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().issuer

            assertNull(actual)
        }

    @Test
    fun `nothing is inserted when Save is not enabled`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(isSaveEnabled = false)
            val expected = emptyList<OtpInfo>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `no label is published when Save is not enabled`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(isSaveEnabled = false)
            val expected = emptyList<AddManualStore.Label>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `HOTP counter is inserted into OtpDb`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(type = OtpType.HOTP, counter = 7L)
            val expected = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(
                    byteArrayOf(72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33),
                ),
                counter = 7L,
            )

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos.single().config

            assertEquals(expected, actual)
        }

    @Test
    fun `insert failure dispatches SaveFailed`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectInserts()
            val expected = AddManualStore.Message.SaveFailed

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `insert failure publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.rejectInserts()
            val expected = emptyList<AddManualStore.Label>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
