package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.GeneratedOtp
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AccountsUiTest : ComposeUiTestBase() {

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
    private val hotpEntry = OtpInfo(
        id = "hotp-id",
        name = "ana",
        issuer = "Office VPN",
        config = hotpConfig,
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
    fun accountRowShowsTheIssuer() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertFirstAccountContains("GitHub")
            }
        }

    @Test
    fun accountRowShowsTheGroupedCode() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertFirstAccountContains("482 913")
            }
        }

    @Test
    fun counterBasedRowShowsTheCounter() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertFirstAccountContains("Counter 12")
            }
        }

    @Test
    fun emptyStateIsDisplayedWithoutAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertEmptyStateIsDisplayed()
            }
        }

    @Test
    fun emptyStateDoesNotExistBeforeTheFirstLoad() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(isEmitting = false),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertEmptyStateDoesNotExist()
            }
        }

    @Test
    fun counterBasedMenuOffersTheNextCode() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                longClickFirstAccount()

                assertNextCodeMenuItemIsDisplayed()
            }
        }

    @Test
    fun timeBasedMenuHasNoNextCode() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                longClickFirstAccount()
                assertEditMenuItemIsDisplayed()

                assertNextCodeMenuItemDoesNotExist()
            }
        }

    @Test
    fun removeSheetTitleNamesTheIssuer() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                longClickFirstAccount()
                clickRemoveMenuItem()

                assertRemoveSheetTitleIsDisplayed("Remove GitHub from mAuth?")
            }
        }

    @Test
    fun confirmedRemovalShowsTheEmptyState() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                longClickFirstAccount()
                clickRemoveMenuItem()
                clickRemoveConfirmButton()

                assertEmptyStateIsDisplayed()
            }
        }

    @Test
    fun copyToastNamesTheIssuer() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                        secureClipboard = FakeSecureClipboard(hasSystemConfirmation = false),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickFirstAccount()

                assertToastTextEquals("GitHub code copied")
            }
        }

    @Test
    fun clickCopiesThePlainCode() =
        runUltronUiTest {
            val clipboard = FakeSecureClipboard(hasSystemConfirmation = true)
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                        secureClipboard = clipboard,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickFirstAccount()
                awaitIdle()

                assertEquals(listOf("482913"), clipboard.copied)
            }
        }

    @Test
    fun addButtonNavigatesToTheAddScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuManualItem()
                waitUntil { navigator.isNavigateToAddManuallyCalled }

                assertTrue(navigator.isNavigateToAddManuallyCalled)
            }
        }

    @Test
    fun searchShowsOnlyTheMatchingAccount() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("vpn")

                assertFirstAccountContains("Office VPN")
            }
        }

    @Test
    fun searchCountNamesTheFoundAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("git")

                assertSearchCountEquals("1 account")
            }
        }

    @Test
    fun clearButtonShowsAllAccountsAgain() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("vpn")
                clickSearchClearButton()

                assertFirstAccountContains("GitHub")
            }
        }

    @Test
    fun noMatchStateNamesTheSearchText() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("zzz")

                assertNoMatchStateContains("No accounts match “zzz”")
            }
        }

    @Test
    fun noMatchClearButtonShowsAllAccountsAgain() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("zzz")
                clickNoMatchClearButton()

                assertFirstAccountContains("GitHub")
            }
        }

    @Test
    fun searchFieldIsDisplayedWithAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertSearchFieldIsDisplayed()
            }
        }

    @Test
    fun searchFieldDoesNotExistWithoutAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                assertSearchFieldDoesNotExist()
            }
        }

    @Test
    fun addButtonIsDisplayedAfterTheSearchedAccountIsRemoved() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("git")
                longClickFirstAccount()
                clickRemoveMenuItem()
                clickRemoveConfirmButton()

                assertAddButtonContains("Add account")
            }
        }

    @Test
    fun addButtonDoesNotExistWhileSearching() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry, hotpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                typeSearch("git")

                assertAddButtonDoesNotExist()
            }
        }

    @Test
    fun addButtonLabelIsDisplayedAtTheTop() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertAddButtonContains("Add account")
            }
        }

    @Test
    fun addButtonLosesItsLabelAfterAScrollDown() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(manyEntries),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                scrollListToEnd()

                assertAddButtonDoesNotContain("Add account")
            }
        }

    @Test
    fun barSearchButtonFocusesTheSearchField() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(manyEntries),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                scrollListToEnd()
                clickBarSearchButton()

                assertSearchFieldIsFocused()
            }
        }

    @Test
    fun lastAccountIsNotCoveredByTheAddButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(manyEntries),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                scrollListToEnd()

                assertAccountIsAboveAddButton(11)
            }
        }

    @Test
    fun moreButtonIsDisplayedWithAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(listOf(totpEntry)),
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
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
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertMoreButtonDescriptionEquals("More")
            }
        }

    @Test
    fun moreButtonDoesNotExistWithoutAccounts() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpGenerator = otpGenerator,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                assertEmptyStateIsDisplayed()

                assertMoreButtonDoesNotExist()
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
                    rootDependencies = FakeAccountsRootDependencies(),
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
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()

                assertMoreMenuExportItemTextEquals("Export accounts")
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
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                clickMoreMenuExportItem()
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
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickMoreButton()
                clickMoreMenuExportItem()

                assertMoreMenuExportItemDoesNotExist()
            }
        }
}
