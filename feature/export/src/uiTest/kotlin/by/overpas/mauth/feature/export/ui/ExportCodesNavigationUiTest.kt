package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_codes_accounts
import by.overpas.mauth.core.strings.export_codes_done_label
import by.overpas.mauth.core.strings.export_codes_next_label
import by.overpas.mauth.core.strings.export_codes_position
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
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ExportCodesNavigationUiTest : ComposeUiTestBase() {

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
    fun previousIsNotEnabledOnTheFirstCode() =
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

                ExportCodesPage.assertPreviousButtonIsNotEnabled()
            }
        }

    @Test
    fun nextOffersTheFollowingCode() =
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

                ExportCodesPage.assertNextButtonTextEquals(
                    getString(Res.string.export_codes_next_label),
                )
            }
        }

    @Test
    fun nextShowsTheSecondCode() =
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

                ExportCodesPage.clickNextButton()

                ExportCodesPage.assertPositionEquals(
                    getString(Res.string.export_codes_position, 2, 3),
                )
            }
        }

    @Test
    fun previousReturnsToTheFirstCode() =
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

                ExportCodesPage.clickNextButton()
                ExportCodesPage.clickPreviousButton()

                ExportCodesPage.assertPositionEquals(
                    getString(Res.string.export_codes_position, 1, 3),
                )
            }
        }

    @Test
    fun lastCodeCountsItsAccounts() =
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

                ExportCodesPage.clickNextButton()
                ExportCodesPage.clickNextButton()

                ExportCodesPage.assertAccountsEquals(
                    getPluralString(Res.plurals.export_codes_accounts, 4, 4),
                )
            }
        }

    @Test
    fun lastCodeReplacesNextWithDone() =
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

                ExportCodesPage.clickNextButton()
                ExportCodesPage.clickNextButton()

                ExportCodesPage.assertDoneButtonTextEquals(
                    getString(Res.string.export_codes_done_label),
                )
            }
        }

    @Test
    fun lastCodeHasNoNextButton() =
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

                ExportCodesPage.clickNextButton()
                ExportCodesPage.clickNextButton()

                ExportCodesPage.assertNextButtonDoesNotExist()
            }
        }

    @Test
    fun singleCodeHasOnlyDone() =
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

                ExportCodesPage.assertDoneButtonTextEquals(
                    getString(Res.string.export_codes_done_label),
                )
            }
        }

    @Test
    fun singleCodeHasNoPreviousButton() =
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

                ExportCodesPage.assertPreviousButtonDoesNotExist()
            }
        }

    @Test
    fun doneClosesTheExport() =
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

                ExportCodesPage.clickDoneButton()

                waitUntil { navigator.closedCount == 1 }

                assertEquals(1, navigator.closedCount)
            }
        }

    @Test
    fun codesCloseButtonClosesTheExport() =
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

                ExportCodesPage.clickCloseButton()

                waitUntil { navigator.closedCount == 1 }

                assertEquals(1, navigator.closedCount)
            }
        }
}
