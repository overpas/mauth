package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.export.di.ExportGraph
import by.overpas.mauth.feature.export.ui.ExportScreen
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.resume
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultExportComponentTest {

    private val entry = OtpInfo(
        id = "a",
        name = "alice",
        issuer = "Alpha",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("AAAAAAAAAA".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val backDispatcher = BackDispatcher()
    private val navigator = FakeExportNavigator()
    private val graph = createGraphFactory<ExportGraph.Factory>()
        .create(
            dependencies = FakeExportAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = FakeOtpDb(listOf(entry)),
            ),
            rootDependencies = FakeExportRootDependencies(exportNavigator = navigator),
        )

    private val sut: ExportScreen by lazy {
        ExportScreenFactory(graph).create(
            componentContext = DefaultComponentContext(
                lifecycle = lifecycle,
                backHandler = backDispatcher,
            ),
        )
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        lifecycle.create()
        lifecycle.resume()
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `export starts at the choice of the way`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Pick
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `transfer codes item opens the account choice`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Choose
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `back button of the account choice returns to the choice of the way`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Pick
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onBackClick()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `system back from the account choice returns to the choice of the way`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Pick
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `show codes opens the warning`() =
        runTest(testDispatcher) {
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            val isWarningShown = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .isWarningShown

            assertTrue(isWarningShown)
        }

    @Test
    fun `cancel closes the warning`() =
        runTest(testDispatcher) {
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onCancelClick()
            advanceUntilIdle()
            val isWarningShown = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .isWarningShown

            assertFalse(isWarningShown)
        }

    @Test
    fun `system back closes the warning`() =
        runTest(testDispatcher) {
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val isWarningShown = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .isWarningShown

            assertFalse(isWarningShown)
        }

    @Test
    fun `system back with the warning open keeps the account choice`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Choose
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `confirm opens the codes`() =
        runTest(testDispatcher) {
            val expected = ExportStep.Codes
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onConfirmClick()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .step

            assertEquals(expected, actual)
        }

    @Test
    fun `confirm closes the warning`() =
        runTest(testDispatcher) {
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onConfirmClick()
            advanceUntilIdle()
            val isWarningShown = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .isWarningShown

            assertFalse(isWarningShown)
        }

    @Test
    fun `system back from the codes clears the codes`() =
        runTest(testDispatcher) {
            val expected = ExportCodesState()
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onConfirmClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val actual = sut.component.state
                .collectCurrentOnBackground()
                .last()
                .codes

            assertEquals(expected, actual)
        }

    @Test
    fun `system back from the choice of the way closes the export`() =
        runTest(testDispatcher) {
            val expected = 1

            val actual = sut.component.run {
                advanceUntilIdle()
                backDispatcher.back()
                advanceUntilIdle()
                navigator.closedCount
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `system back from the codes closes the export`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onConfirmClick()
            advanceUntilIdle()

            val actual = sut.component.run {
                backDispatcher.back()
                advanceUntilIdle()
                navigator.closedCount
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `done closes the export`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.component.onTransferCodesClick()
            advanceUntilIdle()
            sut.component.onShowCodesClick()
            advanceUntilIdle()
            sut.component.onConfirmClick()
            advanceUntilIdle()

            sut.component.onDoneClick()
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }
}
