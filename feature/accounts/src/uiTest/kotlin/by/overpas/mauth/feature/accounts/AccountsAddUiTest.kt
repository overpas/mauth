package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_add_menu_close_label
import by.overpas.mauth.core.strings.accounts_add_menu_import_label
import by.overpas.mauth.core.strings.accounts_add_menu_manual_label
import by.overpas.mauth.core.strings.accounts_add_menu_scan_label
import by.overpas.mauth.core.strings.accounts_empty_import_label
import by.overpas.mauth.core.strings.accounts_toast_account_added
import by.overpas.mauth.core.strings.camera_access_off_manual_label
import by.overpas.mauth.core.strings.camera_access_off_message
import by.overpas.mauth.core.strings.camera_access_off_settings_label
import by.overpas.mauth.core.strings.camera_access_off_title
import by.overpas.mauth.core.strings.camera_access_rationale_confirm_label
import by.overpas.mauth.core.strings.camera_access_rationale_dismiss_label
import by.overpas.mauth.core.strings.camera_access_rationale_message
import by.overpas.mauth.core.strings.camera_access_rationale_note
import by.overpas.mauth.core.strings.camera_access_rationale_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AccountsAddUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )

    @Test
    fun menuItemsAreDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddMenuScanItemTextEquals(getString(Res.string.accounts_add_menu_scan_label))
            }
        }

    @Test
    fun manualMenuItemIsDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddMenuManualItemTextEquals(
                    getString(Res.string.accounts_add_menu_manual_label),
                )
            }
        }

    @Test
    fun addButtonIsNamedAsCloseWhileTheMenuIsOpen() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddButtonDescriptionEquals(
                    getString(Res.string.accounts_add_menu_close_label),
                )
            }
        }

    @Test
    fun menuClosesAfterASecondClickOnTheButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddButton()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun menuClosesAfterAClickOutsideIt() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScrim()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun manualMenuItemNavigatesToTheAddScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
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
    fun importMenuItemIsDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddMenuImportItemTextEquals(
                    getString(Res.string.accounts_add_menu_import_label),
                )
            }
        }

    @Test
    fun importMenuItemNavigatesToTheImportScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuImportItem()
                waitUntil { navigator.isNavigateToImportCalled }

                assertTrue(navigator.isNavigateToImportCalled)
            }
        }

    @Test
    fun emptyListOffersTheImportButton() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertEmptyImportButtonTextEquals(getString(Res.string.accounts_empty_import_label))
            }
        }

    @Test
    fun emptyListImportButtonNavigatesToTheImportScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickEmptyImportButton()
                waitUntil { navigator.isNavigateToImportCalled }

                assertTrue(navigator.isNavigateToImportCalled)
            }
        }

    @Test
    fun emptyListHidesTheImportButtonWhereTheCameraIsNotSupported() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = false),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertEmptyImportButtonDoesNotExist()
            }
        }

    @Test
    fun scanMenuItemExplainsTheCameraBeforeTheFirstAsk() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleTitleEquals(
                    getString(Res.string.camera_access_rationale_title),
                )
            }
        }

    @Test
    fun rationaleExplainsWhyTheCameraIsUsed() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleMessageEquals(
                    getString(Res.string.camera_access_rationale_message),
                )
            }
        }

    @Test
    fun rationaleTellsAboutThePhonePrompt() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleNoteEquals(getString(Res.string.camera_access_rationale_note))
            }
        }

    @Test
    fun rationaleOffersNotNow() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleDismissButtonTextEquals(
                    getString(Res.string.camera_access_rationale_dismiss_label),
                )
            }
        }

    @Test
    fun rationaleOffersToUseTheCamera() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleConfirmButtonTextEquals(
                    getString(Res.string.camera_access_rationale_confirm_label),
                )
            }
        }

    @Test
    fun notNowClosesTheRationale() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()
                clickCameraRationaleDismissButton()

                assertCameraRationaleDoesNotExist()
            }
        }

    @Test
    fun useTheCameraMarksTheCameraAsAsked() =
        runUltronUiTest {
            val cameraAccess = FakeCameraAccess(CameraAccessStatus.NotAsked, isSupported = true)
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(cameraAccess = cameraAccess),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()
                clickCameraRationaleConfirmButton()
                waitUntil { cameraAccess.askedCount > 0 }

                assertEquals(1, cameraAccess.askedCount)
            }
        }

    @Test
    fun scanMenuItemTellsThatTheCameraIsOffAfterADenial() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffTitleEquals(getString(Res.string.camera_access_off_title))
            }
        }

    @Test
    fun cameraOffSheetExplainsWhatToDo() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffMessageEquals(getString(Res.string.camera_access_off_message))
            }
        }

    @Test
    fun cameraOffSheetOffersEnterManually() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffManualButtonTextEquals(
                    getString(Res.string.camera_access_off_manual_label),
                )
            }
        }

    @Test
    fun cameraOffSheetOffersOpenSettings() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffSettingsButtonTextEquals(
                    getString(Res.string.camera_access_off_settings_label),
                )
            }
        }

    @Test
    fun cameraOffSheetEnterManuallyNavigatesToTheAddScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()
                clickCameraOffManualButton()
                waitUntil { navigator.isNavigateToAddManuallyCalled }

                assertTrue(navigator.isNavigateToAddManuallyCalled)
            }
        }

    @Test
    fun cameraOffSheetOpenSettingsOpensTheSettings() =
        runUltronUiTest {
            val cameraAccess = FakeCameraAccess(CameraAccessStatus.Denied, isSupported = true)
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(cameraAccess = cameraAccess),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()
                clickCameraOffSettingsButton()
                waitUntil { cameraAccess.openedSettingsCount > 0 }

                assertEquals(1, cameraAccess.openedSettingsCount)
            }
        }

    @Test
    fun scanMenuItemNavigatesToTheScannerWhenTheCameraAccessIsOn() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                clickAddMenuScanItem()
                waitUntil { navigator.isNavigateToScanCalled }

                assertTrue(navigator.isNavigateToScanCalled)
            }
        }

    @Test
    fun addedAccountShowsTheMessage() =
        runUltronUiTest {
            val rootDependencies = FakeAccountsRootDependencies()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    rootDependencies = rootDependencies,
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                rootDependencies.accountResults.post(AccountResult.Added("github-id"))

                assertToastTextEquals(getString(Res.string.accounts_toast_account_added))
            }
        }

    @Test
    fun addedAccountIsMarkedInTheList() =
        runUltronUiTest {
            val rootDependencies = FakeAccountsRootDependencies()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        otpDb = FakeOtpDb(
                            listOf(
                                OtpInfo(
                                    id = "github-id",
                                    name = "octocat@example.com",
                                    issuer = "GitHub",
                                    config = TotpConfig(
                                        hashingAlgorithm = HashingAlgorithm.SHA1,
                                        digits = 6,
                                        secret = Secret("Hello, world!".encodeToByteArray()),
                                        period = 30.seconds,
                                    ),
                                ),
                            ),
                        ),
                    ),
                    rootDependencies = rootDependencies,
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                rootDependencies.accountResults.post(AccountResult.Added("github-id"))

                assertFirstAccountIsMarked()
            }
        }
}
