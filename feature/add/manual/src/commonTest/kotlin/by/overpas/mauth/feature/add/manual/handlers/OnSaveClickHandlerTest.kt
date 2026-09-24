package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.otp.HashingAlgorithm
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
}
