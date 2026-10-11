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
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.CounterError
import by.overpas.mauth.feature.add.manual.CounterValidator
import by.overpas.mauth.feature.add.manual.FakeOtpDb
import by.overpas.mauth.feature.add.manual.NameError
import by.overpas.mauth.feature.add.manual.NameValidator
import by.overpas.mauth.feature.add.manual.SecretError
import by.overpas.mauth.feature.add.manual.SecretValidator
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
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<AddManualStore.State, AddManualStore.Message, Nothing, AddManualStore.Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnSaveClickHandler(
        otpDb = otpDb,
        idGenerator = idGenerator,
        validator = AddManualValidator(
            nameValidator = NameValidator(),
            secretValidator = SecretValidator(),
            counterValidator = CounterValidator(),
        ),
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
                    secret = Secret(byteArrayOf(72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33)),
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
            val expected = Secret(byteArrayOf(72, 101, 108, 108, 111, 44, 32, 87, 111, 114, 108, 100, 33))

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
    fun `empty name dispatches name error`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(name = "")
            val expected = AddManualStore.Message.NameErrorChanged(NameError.Empty)

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `empty secret dispatches secret error`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(secret = "")
            val expected = AddManualStore.Message.SecretErrorChanged(SecretError.Empty)

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `invalid fields dispatch an InvalidFields failure`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(name = "", secret = "")
            val expected = AddManualStore.Message.SaveFailed(AddManualStore.SaveFailure.InvalidFields(1))

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `nothing is inserted when fields are invalid`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(name = "", secret = "")
            val expected = emptyList<OtpInfo>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `no label is published when fields are invalid`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(name = "", secret = "")
            val expected = emptyList<AddManualStore.Label>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `HOTP empty counter dispatches counter error`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(type = OtpType.HOTP, counter = null)
            val expected = AddManualStore.Message.CounterErrorChanged(CounterError.Empty)

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `HOTP empty counter opens additional properties`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(type = OtpType.HOTP, counter = null)
            val expected = AddManualStore.Message.AdditionalPropertiesShown

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `HOTP counter is inserted into OtpDb`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(type = OtpType.HOTP, counter = 7L)

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = (otpDb.otpInfos.single().config as HotpConfig).counter

            assertEquals(7L, actual)
        }

    @Test
    fun `failure id grows on a second failed tap`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = stateFlow.value.copy(name = "", failedSaveCount = 1)
            val expected = AddManualStore.Message.SaveFailed(AddManualStore.SaveFailure.InvalidFields(2))

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `insert failure dispatches a StoreError failure`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.insertFailure = IllegalStateException("disk full")
            val expected = AddManualStore.Message.SaveFailed(AddManualStore.SaveFailure.StoreError(1))

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `insert failure publishes no label`() =
        with(testSafeCoroutineExecutorScope) {
            otpDb.insertFailure = IllegalStateException("disk full")
            val expected = emptyList<AddManualStore.Label>()

            sut.runWith(AddManualStore.Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
