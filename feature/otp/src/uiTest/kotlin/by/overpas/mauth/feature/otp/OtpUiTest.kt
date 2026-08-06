package by.overpas.mauth.feature.otp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.otp.di.OtpGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class OtpUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry())
    private val graph = createGraphFactory<OtpGraph.Factory>()
        .create(
            dependencies = createGraphFactory<TestOtpDependenciesGraph.Factory>()
                .create(
                    otpDb = FakeOtpDb(
                        listOf(
                            OtpInfo(
                                id = "id",
                                name = "name",
                                issuer = "issuer",
                                config = HotpConfig(
                                    hashingAlgorithm = HashingAlgorithm.SHA1,
                                    digits = 6,
                                    key = "Hello, world!".encodeToByteArray(),
                                    counter = 42L,
                                ),
                            ),
                        ),
                    ),
                    mainDispatcher = Dispatchers.Main,
                    computationDispatcher = Dispatchers.Unconfined,
                ),
        )
    private val component = graph.componentFactory.create(componentContext)

    @Test
    fun computedOtpIsDisplayed() = runComposeUiTest {
        with(
            receiver = OtpPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertDisplayedOtpEquals("439256")
        }
    }
}
