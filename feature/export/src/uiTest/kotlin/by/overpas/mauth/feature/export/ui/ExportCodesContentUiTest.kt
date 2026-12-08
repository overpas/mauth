package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_codes_accounts
import by.overpas.mauth.core.strings.export_codes_close_description
import by.overpas.mauth.core.strings.export_codes_help
import by.overpas.mauth.core.strings.export_codes_position
import by.overpas.mauth.core.strings.export_single_codes_help
import by.overpas.mauth.core.strings.export_single_codes_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.export.ExportScreenFactory
import by.overpas.mauth.feature.export.FakeExportAppDependencies
import by.overpas.mauth.feature.export.FakeExportFlowDependencies
import by.overpas.mauth.feature.export.FakeExportNavigator
import by.overpas.mauth.feature.export.FakeOtpDb
import by.overpas.mauth.feature.export.di.ExportGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ExportCodesContentUiTest : ComposeUiTestBase() {

    private val githubEntry = OtpInfo(
        id = "github",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("AAAAAAAAAA".encodeToByteArray()),
            period = 30.seconds,
        ),
    )
    private val vpnEntry = OtpInfo(
        id = "vpn",
        name = "ana",
        issuer = "Office VPN",
        config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("CCCCCCCCCC".encodeToByteArray()),
            counter = 12L,
        ),
    )
    private val manyEntries = List(24) { index ->
        githubEntry.copy(
            id = "id-$index",
            name = "user$index",
            config = (githubEntry.config as TotpConfig).copy(
                secret = Secret("secret-$index".encodeToByteArray()),
            ),
        )
    }
    private val navigator = FakeExportNavigator()
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())

    @Test
    fun codesCloseButtonIsNamedClose() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertCloseDescriptionEquals(
                    getString(Res.string.export_codes_close_description),
                )
            }
        }

    @Test
    fun codesShowTheFirstPosition() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(manyEntries),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertPositionEquals(
                    getString(Res.string.export_codes_position, 1, 3),
                )
            }
        }

    @Test
    fun codesShowTheQrCode() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertQrIsDisplayed()
            }
        }

    @Test
    fun codesCountTheAccountsOnTheFirstCode() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(manyEntries),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertAccountsEquals(
                    getPluralString(Res.plurals.export_codes_accounts, 10, 10),
                )
            }
        }

    @Test
    fun codesCountOneAccountInTheSingular() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertAccountsEquals(
                    getPluralString(Res.plurals.export_codes_accounts, 1, 1),
                )
            }
        }

    @Test
    fun codesExplainHowToScan() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertHelpEquals(getString(Res.string.export_codes_help))
            }
        }

    @Test
    fun singleCodesShowTheTitle() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertTitleEquals(getString(Res.string.export_single_codes_title))
            }
        }

    @Test
    fun singleCodesShowTheAccountOfTheCode() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertAccountTitleEquals("GitHub")
                ExportCodesPage.assertAccountSubtitleEquals("octocat@example.com")
            }
        }

    @Test
    fun singleCodesShowNoSubtitleWithoutAName() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry.copy(name = null))),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertAccountTitleEquals("GitHub")
                ExportCodesPage.assertAccountSubtitleDoesNotExist()
            }
        }

    @Test
    fun singleCodesExplainHowToScan() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertHelpEquals(getString(Res.string.export_single_codes_help))
            }
        }

    @Test
    fun singleCodesShowTheProgressLine() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        flowDependencies = FakeExportFlowDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickSingleItem()
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickConfirmButton()

                ExportCodesPage.assertProgressLineDescriptionEquals(
                    getString(Res.string.export_codes_position, 1, 2),
                )
            }
        }
}
