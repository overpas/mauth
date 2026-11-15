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
    fun `system back from the choice of the way is left to the root`() =
        runTest(testDispatcher) {
            val isHandled = sut.component.run {
                advanceUntilIdle()
                backDispatcher.back()
            }

            assertFalse(isHandled)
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
}
