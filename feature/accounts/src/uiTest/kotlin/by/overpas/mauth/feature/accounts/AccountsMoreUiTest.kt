package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_more_app_lock_label
import by.overpas.mauth.core.strings.accounts_more_button_description
import by.overpas.mauth.core.strings.accounts_more_export_label
import by.overpas.mauth.core.strings.accounts_more_sync_label
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsAppDependencies
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AccountsMoreUiTest : ComposeUiTestBase() {

    private val totpConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        period = 30.seconds,
    )
    private val hotpConfig = HotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("Hello, world!".encodeToByteArray()),
        counter = 12L,
    )
    private val totpEntry = OtpInfo(
        id = "totp-id",
        name = "octocat@example.com",
        issuer = "GitHub",
        config = totpConfig,
    )
    private val manyEntries = List(12) { index ->
        totpEntry.copy(id = "totp-$index", issuer = "Issuer $index")
    }
    private val otpGenerator = FakeOtpGenerator(
        otps = mapOf(
            totpConfig to GeneratedOtp(code = "482913", secondsLeft = 18),
            hotpConfig to GeneratedOtp(code = "640285", secondsLeft = null),
        ),
    )
    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )

    @Test
    fun moreButtonIsDisplayedWithAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertMoreButtonIsDisplayed()
            }
        }

    @Test
    fun moreButtonIsNamedMore() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertMoreButtonDescriptionEquals(
                    getString(Res.string.accounts_more_button_description),
                )
            }
        }

    @Test
    fun moreButtonIsDisplayedWithoutAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                assertMoreButtonIsDisplayed()
            }
        }

    @Test
    fun moreMenuOffersOnlyTheSyncItemWithoutAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                clickMoreButton()

                assertMoreMenuSyncItemTextEquals(
                    getString(Res.string.accounts_more_sync_label),
                )
                assertMoreMenuExportItemDoesNotExist()
            }
        }

    @Test
    fun barMoreButtonIsDisplayedAfterAScroll() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(manyEntries),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                scrollListToEnd()

                assertBarMoreButtonIsDisplayed()
            }
        }

    @Test
    fun moreMenuOffersTheExportItem() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()

                assertMoreMenuExportItemTextEquals(
                    getString(Res.string.accounts_more_export_label),
                )
            }
        }

    @Test
    fun exportItemNavigatesToTheExportScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                clickMoreMenuExportItem()
                waitForIdle()
                waitUntil { navigator.isNavigateToExportCalled }

                assertTrue(navigator.isNavigateToExportCalled)
            }
        }

    @Test
    fun exportItemClosesTheMenu() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                clickMoreMenuExportItem()

                assertMoreMenuExportItemDoesNotExist()
            }
        }

    @Test
    fun moreMenuOffersTheSyncItemWithAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()

                assertMoreMenuSyncItemTextEquals(
                    getString(Res.string.accounts_more_sync_label),
                )
            }
        }

    @Test
    fun syncItemNavigatesToTheSyncScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                clickMoreButton()
                clickMoreMenuSyncItem()
                waitForIdle()
                waitUntil { navigator.isNavigateToGoogleDriveSyncCalled }

                assertTrue(navigator.isNavigateToGoogleDriveSyncCalled)
            }
        }

    @Test
    fun syncItemClosesTheMenu() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                clickMoreButton()
                clickMoreMenuSyncItem()

                assertMoreMenuSyncItemDoesNotExist()
            }
        }

    @Test
    fun appLockItemIsOfferedWithoutAccountsWhenTheLockIsAvailable() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = object : AccountsAppDependencies by FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ) {
                        override val screenLock = FakeScreenLock(isSupported = true)
                    },
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                clickMoreButton()

                assertMoreMenuAppLockItemTextEquals(
                    getString(Res.string.accounts_more_app_lock_label),
                )
            }
        }

    @Test
    fun appLockItemIsOfferedWithAccountsWhenTheLockIsAvailable() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = object : AccountsAppDependencies by FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ) {
                        override val screenLock = FakeScreenLock(isSupported = true)
                    },
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()

                assertMoreMenuAppLockItemTextEquals(
                    getString(Res.string.accounts_more_app_lock_label),
                )
            }
        }

    @Test
    fun appLockItemIsAbsentWhenTheLockIsNotAvailable() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                assertMoreMenuSyncItemIsDisplayed()

                assertMoreMenuAppLockItemDoesNotExist()
            }
        }

    @Test
    fun appLockItemNavigatesToTheAppLockScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = object : AccountsAppDependencies by FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ) {
                        override val screenLock = FakeScreenLock(isSupported = true)
                    },
                    flowDependencies = FakeAccountsFlowDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                clickMoreMenuAppLockItem()
                waitForIdle()
                waitUntil { navigator.isNavigateToAppLockSettingsCalled }

                assertTrue(navigator.isNavigateToAppLockSettingsCalled)
            }
        }
}
