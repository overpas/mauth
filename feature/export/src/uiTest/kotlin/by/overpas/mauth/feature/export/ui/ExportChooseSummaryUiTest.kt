package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertChooseShowButtonTextEquals("Show 1 code for 1 account")
            }
        }

    @Test
    fun showButtonNamesOneCodeForTwoAccounts() =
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

                clickPickCodesItem()

                assertChooseShowButtonTextEquals("Show 1 code for 2 accounts")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertChooseShowButtonTextEquals("Show 3 codes for 24 accounts")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()
                clickChooseItem(0)
                clickChooseItem(1)
                clickChooseItem(2)
                clickChooseItem(3)

                assertChooseShowButtonTextEquals("Show 2 codes for 20 accounts")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()
                clickChooseTickAllButton()

                assertChooseShowButtonTextEquals("Show codes")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()
                clickChooseTickAllButton()

                assertChooseShowButtonIsNotEnabled()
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()
                clickChooseTickAllButton()

                assertChooseHintEquals("Tick at least one account")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertChooseHintDoesNotExist()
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertUnavailableHeadingEquals("Cannot be exported")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertUnavailableMessageEquals(
                    "Transfer codes hold only 30-second codes with 6 or 8 digits.",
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertUnavailableItemContains(0, "Slow")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertUnavailableItemContains(1, "cy")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertChooseTickedLineEquals("2 of 2 accounts ticked")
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()

                assertUnavailableHeadingDoesNotExist()
            }
        }

    @Test
    fun noExportableAccountsShowZeroOfZero() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(slowEntry)),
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

                clickPickCodesItem()

                assertChooseTickedLineEquals("0 of 0 accounts ticked")
            }
        }

    @Test
    fun noExportableAccountsDisableTheShowButton() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(slowEntry)),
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

                clickPickCodesItem()

                assertChooseShowButtonIsNotEnabled()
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
                        rootDependencies = FakeExportRootDependencies(
                            exportNavigator = navigator,
                        ),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )

            with(ExportPage) {
                setContent(screen)

                clickPickCodesItem()
                clickChooseShowButton()

                assertWarningTitleEquals("Show the secret keys?")
            }
        }
}
