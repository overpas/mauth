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
class ExportChooseSelectionUiTest : ComposeUiTestBase() {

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
    private val bankEntry = OtpInfo(
        id = "bank",
        name = "ana",
        issuer = "Bank",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = Secret("BBBBBBBBBB".encodeToByteArray()),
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
    fun chooseBackButtonIsNamedBack() =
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

                assertChooseBackDescriptionEquals("Back")
            }
        }

    @Test
    fun chooseBackButtonReturnsToThePick() =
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
                clickChooseBackButton()

                assertPickIsDisplayed()
            }
        }

    @Test
    fun allAccountsAreTickedAtTheStart() =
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

                assertChooseTickedLineEquals("2 of 2 accounts ticked")
            }
        }

    @Test
    fun untickAllIsOfferedWhenAllAreTicked() =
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

                assertChooseTickAllButtonTextEquals("Untick all")
            }
        }

    @Test
    fun rowShowsTheIssuerAndTheName() =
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

                assertChooseItemContains(0, "GitHub")
                assertChooseItemContains(0, "octocat@example.com")
            }
        }

    @Test
    fun totpRowShowsThePeriod() =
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

                assertChooseItemContains(0, "TOTP · 30 s")
            }
        }

    @Test
    fun eightDigitRowShowsTheDigits() =
        runUltronUiTest {
            val screen = ExportScreenFactory(
                createGraphFactory<ExportGraph.Factory>()
                    .create(
                        dependencies = FakeExportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = FakeOtpDb(listOf(githubEntry, bankEntry, vpnEntry)),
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

                assertChooseItemContains(1, "TOTP · 8 digits")
            }
        }

    @Test
    fun hotpRowShowsItsType() =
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

                assertChooseItemContains(1, "HOTP")
            }
        }

    @Test
    fun rowClickUnticksTheAccount() =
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
                clickChooseItem(0)

                assertChooseTickedLineEquals("1 of 2 accounts ticked")
            }
        }

    @Test
    fun tickAllIsOfferedAfterARowIsUnticked() =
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
                clickChooseItem(0)

                assertChooseTickAllButtonTextEquals("Tick all")
            }
        }

    @Test
    fun tickAllTicksEveryAccount() =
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
                clickChooseItem(0)
                clickChooseTickAllButton()

                assertChooseTickedLineEquals("2 of 2 accounts ticked")
            }
        }

    @Test
    fun untickAllUnticksEveryAccount() =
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

                assertChooseTickedLineEquals("0 of 2 accounts ticked")
            }
        }
}
