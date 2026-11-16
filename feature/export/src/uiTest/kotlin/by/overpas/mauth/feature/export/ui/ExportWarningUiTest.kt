package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_accounts_count
import by.overpas.mauth.core.strings.export_choose_ticked_line
import by.overpas.mauth.core.strings.export_codes_title
import by.overpas.mauth.core.strings.export_warning_cancel_label
import by.overpas.mauth.core.strings.export_warning_confirm_label
import by.overpas.mauth.core.strings.export_warning_message
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.export.ExportScreenFactory
import by.overpas.mauth.feature.export.FakeExportAppDependencies
import by.overpas.mauth.feature.export.FakeExportNavigator
import by.overpas.mauth.feature.export.FakeExportRootDependencies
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
class ExportWarningUiTest : ComposeUiTestBase() {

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
    private val navigator = FakeExportNavigator()
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())

    @Test
    fun warningNamesTheTickedAccounts() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportWarningPage.assertMessageEquals(
                    getString(
                        Res.string.export_warning_message,
                        getPluralString(Res.plurals.export_accounts_count, 2, 2),
                    ),
                )
            }
        }

    @Test
    fun warningNamesOneAccountInTheSingular() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportWarningPage.assertMessageEquals(
                    getString(
                        Res.string.export_warning_message,
                        getPluralString(Res.plurals.export_accounts_count, 1, 1),
                    ),
                )
            }
        }

    @Test
    fun warningOffersToShowTheCodes() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportWarningPage.assertConfirmButtonTextEquals(
                    getString(Res.string.export_warning_confirm_label),
                )
            }
        }

    @Test
    fun warningOffersToCancel() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportWarningPage.assertCancelButtonTextEquals(
                    getString(Res.string.export_warning_cancel_label),
                )
            }
        }

    @Test
    fun cancelClosesTheWarning() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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
                ExportWarningPage.clickCancelButton()

                ExportWarningPage.assertDoesNotExist()
            }
        }

    @Test
    fun cancelKeepsTheTicks() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                ExportPickPage.clickCodesItem()
                ExportChoosePage.clickItem(0)
                ExportChoosePage.clickShowButton()
                ExportWarningPage.clickCancelButton()

                ExportChoosePage.assertTickedLineEquals(
                    getString(Res.string.export_choose_ticked_line, 1, 2),
                )
            }
        }

    @Test
    fun tapOutsideClosesTheWarning() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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
                ExportWarningPage.clickOutside()

                ExportWarningPage.assertDoesNotExist()
            }
        }

    @Test
    fun confirmOpensTheCodes() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportCodesPage.assertTitleEquals(getString(Res.string.export_codes_title))
            }
        }

    @Test
    fun confirmClosesTheWarning() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry)),
                        ),
                        rootDependencies = FakeExportRootDependencies(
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

                ExportWarningPage.assertDoesNotExist()
            }
        }
}
