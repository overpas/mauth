package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_accounts_count
import by.overpas.mauth.core.strings.export_choose_hint
import by.overpas.mauth.core.strings.export_choose_show_empty_label
import by.overpas.mauth.core.strings.export_choose_show_label
import by.overpas.mauth.core.strings.export_choose_show_single_label
import by.overpas.mauth.core.strings.export_choose_ticked_line
import by.overpas.mauth.core.strings.export_choose_unavailable_heading
import by.overpas.mauth.core.strings.export_choose_unavailable_message
import by.overpas.mauth.core.strings.export_codes_count
import by.overpas.mauth.core.strings.export_warning_title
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
class ExportChooseSummaryUiTest : ComposeUiTestBase() {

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
    private val slowEntry = OtpInfo(
        id = "slow",
        name = "bob",
        issuer = "Slow",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("DDDDDDDDDD".encodeToByteArray()),
            period = 60.seconds,
        ),
    )
    private val oddEntry = OtpInfo(
        id = "odd",
        name = "cy",
        issuer = null,
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 7,
            secret = Secret("EEEEEEEEEE".encodeToByteArray()),
            period = 30.seconds,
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
    fun showButtonNamesOneCodeForOneAccount() =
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

                ExportChoosePage.assertShowButtonTextEquals(
                    getString(
                        Res.string.export_choose_show_label,
                        getPluralString(Res.plurals.export_codes_count, 1, 1),
                        getPluralString(Res.plurals.export_accounts_count, 1, 1),
                    ),
                )
            }
        }

    @Test
    fun showButtonNamesThreeCodesForTwentyFourAccounts() =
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

                ExportChoosePage.assertShowButtonTextEquals(
                    getString(
                        Res.string.export_choose_show_label,
                        getPluralString(Res.plurals.export_codes_count, 3, 3),
                        getPluralString(Res.plurals.export_accounts_count, 24, 24),
                    ),
                )
            }
        }

    @Test
    fun showButtonFollowsTheTicks() =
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
                ExportChoosePage.clickItem(0)
                ExportChoosePage.clickItem(1)
                ExportChoosePage.clickItem(2)
                ExportChoosePage.clickItem(3)

                ExportChoosePage.assertShowButtonTextEquals(
                    getString(
                        Res.string.export_choose_show_label,
                        getPluralString(Res.plurals.export_codes_count, 2, 2),
                        getPluralString(Res.plurals.export_accounts_count, 20, 20),
                    ),
                )
            }
        }

    @Test
    fun showButtonIsDisabledWithNoTick() =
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
                ExportChoosePage.clickTickAllButton()

                ExportChoosePage.assertShowButtonTextEquals(
                    getString(Res.string.export_choose_show_empty_label),
                )
            }
        }

    @Test
    fun showButtonIsNotEnabledWithNoTick() =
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
                ExportChoosePage.clickTickAllButton()

                ExportChoosePage.assertShowButtonIsNotEnabled()
            }
        }

    @Test
    fun hintAsksToTickAnAccountWithNoTick() =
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
                ExportChoosePage.clickTickAllButton()

                ExportChoosePage.assertHintEquals(getString(Res.string.export_choose_hint))
            }
        }

    @Test
    fun hintDoesNotExistWithATick() =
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

                ExportChoosePage.assertHintDoesNotExist()
            }
        }

    @Test
    fun unavailableHeadingIsDisplayedForOtherPeriodsAndDigits() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry, slowEntry, oddEntry)),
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

                ExportChoosePage.assertUnavailableHeadingEquals(
                    getString(Res.string.export_choose_unavailable_heading),
                )
            }
        }

    @Test
    fun unavailableMessageExplainsTheLimit() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry, slowEntry, oddEntry)),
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

                ExportChoosePage.assertUnavailableMessageEquals(
                    getString(Res.string.export_choose_unavailable_message),
                )
            }
        }

    @Test
    fun unavailableRowShowsAPeriodThatTransferCodesCannotHold() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry, slowEntry, oddEntry)),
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

                ExportChoosePage.assertUnavailableItemContains(0, "Slow")
            }
        }

    @Test
    fun unavailableRowWithoutIssuerShowsTheName() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry, slowEntry, oddEntry)),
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

                ExportChoosePage.assertUnavailableItemContains(1, "cy")
            }
        }

    @Test
    fun unavailableAccountsAreNotCounted() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, vpnEntry, slowEntry, oddEntry)),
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

                ExportChoosePage.assertTickedLineEquals(
                    getString(Res.string.export_choose_ticked_line, 2, 2),
                )
            }
        }

    @Test
    fun unavailableHeadingDoesNotExistWhenAllCanBeExported() =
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

                ExportChoosePage.assertUnavailableHeadingDoesNotExist()
            }
        }

    @Test
    fun showButtonOpensTheWarning() =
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

                ExportWarningPage.assertTitleEquals(getString(Res.string.export_warning_title))
            }
        }

    @Test
    fun singleCodesShowOneCodePerTickedAccount() =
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

                ExportPickPage.clickSingleItem()

                ExportChoosePage.assertShowButtonTextEquals(
                    getString(
                        Res.string.export_choose_show_single_label,
                        getPluralString(Res.plurals.export_codes_count, 24, 24),
                    ),
                )
            }
        }
}
