package by.overpas.mauth.feature.otp

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.otp.di.OtpGraph
import by.overpas.mauth.feature.otp.ui.OtpPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OtpUiTest : ComposeUiTestBase() {

    private val otpDb = FakeOtpDb(
        listOf(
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
    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createGraphFactory<OtpGraph.Factory>()
        .create(
            dependencies = createGraphFactory<TestOtpDependenciesGraph.Factory>()
                .create(
                    otpDb = otpDb,
                    mainDispatcher = Dispatchers.Main,
                    computationDispatcher = Dispatchers.Main,
                ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun computedOtpIsDisplayed() =
        runUltronUiTest {
            with(OtpPage) {
                setContent(component)

                assertDisplayedOtpsEqual("439256")
            }
        }

    @Test
    fun allOtpsAreDisplayed() =
        runUltronUiTest {
            with(OtpPage) {
                setContent(PreviewOtpComponent())

                assertDisplayedOtpsEqual("123456", "654321")
            }
        }

    @Test
    fun noOtpIsDisplayedWhenThereAreNoEntries() =
        runUltronUiTest {
            otpDb.update(emptyList())

            with(OtpPage) {
                setContent(component)

                assertDisplayedOtpsEqual()
            }
        }
}
