package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.platform.CameraAccessStatus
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
class AccountsAddUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )

    @Test
    fun menuItemsAreDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()

                assertAddMenuScanItemTextEquals("Scan QR code")
            }
        }

    @Test
    fun manualMenuItemIsDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()

                assertAddMenuManualItemTextEquals("Enter manually")
            }
        }

    @Test
    fun addButtonIsNamedAsCloseWhileTheMenuIsOpen() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()

                assertAddButtonDescriptionEquals("Close menu")
            }
        }

    @Test
    fun menuClosesAfterASecondClickOnTheButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddButton()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun menuClosesAfterAClickOutsideIt() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScrim()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun manualMenuItemNavigatesToTheAddScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuManualItem()
                waitUntil { navigator.isNavigateToAddManuallyCalled }

                assertTrue(navigator.isNavigateToAddManuallyCalled)
            }
        }

    @Test
    fun importMenuItemIsDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()

                assertAddMenuImportItemTextEquals("Import from another app")
            }
        }

    @Test
    fun importMenuItemNavigatesToTheImportScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuImportItem()
                waitUntil { navigator.isNavigateToImportCalled }

                assertTrue(navigator.isNavigateToImportCalled)
            }
        }

    @Test
    fun emptyListOffersTheImportButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                assertEmptyImportButtonTextEquals("Import from another app")
            }
        }

    @Test
    fun emptyListImportButtonNavigatesToTheImportScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickEmptyImportButton()
                waitUntil { navigator.isNavigateToImportCalled }

                assertTrue(navigator.isNavigateToImportCalled)
            }
        }

    @Test
    fun emptyListHidesTheImportButtonWhereTheCameraIsNotSupported() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = false),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                assertEmptyImportButtonDoesNotExist()
            }
        }

    @Test
    fun scanMenuItemExplainsTheCameraBeforeTheFirstAsk() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleTitleEquals("Let mAuth use the camera?")
            }
        }

    @Test
    fun rationaleExplainsWhyTheCameraIsUsed() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleMessageEquals(
                    "mAuth uses the camera only to read the QR code that a site shows when you " +
                        "turn on two-factor sign-in. It records nothing and sends nothing.",
                )
            }
        }

    @Test
    fun rationaleTellsAboutThePhonePrompt() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleNoteEquals("Next, your phone asks you to allow camera access.")
            }
        }

    @Test
    fun rationaleOffersNotNow() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleDismissButtonTextEquals("Not now")
            }
        }

    @Test
    fun rationaleOffersToUseTheCamera() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraRationaleConfirmButtonTextEquals("Use the camera")
            }
        }

    @Test
    fun notNowClosesTheRationale() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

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
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(cameraAccess = cameraAccess),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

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
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffTitleEquals("Camera access is off")
            }
        }

    @Test
    fun cameraOffSheetExplainsWhatToDo() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffMessageEquals(
                    "mAuth needs the camera to read QR codes. Turn on camera access for mAuth " +
                        "in Settings, or type in the account details.",
                )
            }
        }

    @Test
    fun cameraOffSheetOffersEnterManually() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffManualButtonTextEquals("Enter manually")
            }
        }

    @Test
    fun cameraOffSheetOffersOpenSettings() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()

                assertCameraOffSettingsButtonTextEquals("Open settings")
            }
        }

    @Test
    fun cameraOffSheetEnterManuallyNavigatesToTheAddScreen() =
        runUltronUiTest {
            val navigator = FakeAccountsNavigator()
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Denied,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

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
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(cameraAccess = cameraAccess),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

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
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                clickAddButton()
                clickAddMenuScanItem()
                waitUntil { navigator.isNavigateToScanCalled }

                assertTrue(navigator.isNavigateToScanCalled)
            }
        }

    @Test
    fun addedAccountShowsTheMessage() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                component.onAccountAdded("github-id")

                assertToastTextEquals("Account added")
            }
        }

    @Test
    fun addedAccountIsMarkedInTheList() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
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
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                component.onAccountAdded("github-id")

                assertFirstAccountIsMarked()
            }
        }
}
