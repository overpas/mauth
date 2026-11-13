package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.accounts.ui.AccountsToast
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AccountsImageUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(
        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
    )
    private val githubText =
        "otpauth://totp/GitHub:octocat?secret=JBSWY3DPFQQHO33SNRSCC&issuer=GitHub"
    private val nameOnlyText = "otpauth://totp/octocat?secret=JBSWY3DPFQQHO33SNRSCC"

    private val existingNameOnlyAccount = OtpInfo(
        id = "octocat-id",
        name = "octocat",
        issuer = null,
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            period = 30.seconds,
        ),
    )

    private val existingAccount = OtpInfo(
        id = "github-id",
        name = "octocat",
        issuer = "GitHub",
        config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret("Hello, world!".encodeToByteArray()),
            period = 30.seconds,
        ),
    )

    @Test
    fun imageMenuItemIsDisplayedAfterAClickOnTheAddButton() =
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

                assertAddMenuImageItemTextEquals("Choose QR image")
            }
        }

    @Test
    fun menuItemsAreOrderedFromTopToBottomOnPhones() =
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
                assertAddMenuImageItemIsDisplayed()

                assertAddMenuItemsAreInOrder()
            }
        }

    @Test
    fun desktopMenuHasTheManualAndTheImageItems() =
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

                clickAddButton()

                assertAddMenuManualItemIsDisplayed()
                assertAddMenuImageItemIsDisplayed()
            }
        }

    @Test
    fun desktopMenuHasNoScanItem() =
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

                clickAddButton()
                assertAddMenuImageItemIsDisplayed()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun desktopMenuHasNoImportItem() =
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

                clickAddButton()
                assertAddMenuImageItemIsDisplayed()

                assertAddMenuImportItemDoesNotExist()
            }
        }

    @Test
    fun imageMenuItemClickClosesTheMenu() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                clickAddButton()

                clickAddMenuImageItem()

                assertAddMenuImageItemDoesNotExist()
            }
        }

    @Test
    fun imageMenuItemClickLaunchesThePickerOnce() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)
            val launches = mutableListOf<Unit>()

            with(AccountsPage) {
                setContent(component, onImagePickerLaunch = { launches.add(Unit) })
                clickAddButton()

                clickAddMenuImageItem()

                waitUntil { launches.size == 1 && !component.state.value.isImagePickerRequested }
            }
        }

    @Test
    fun readingMessageIsDisplayedWhileTheImageIsRead() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            dependencies.qrImageReader.gate = CompletableDeferred()
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                component.onImagePicked(FakePickedImage())

                assertImageReadingTextEquals("Reading the image…")
            }
        }

    @Test
    fun readingMessageIsHiddenWithoutAReading() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                assertImageReadingDoesNotExist()
            }
        }

    @Test
    fun noCodeSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemTitleEquals("No QR code in this image")
            }
        }

    @Test
    fun notAnAccountSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.Codes(
                listOf("https://example.com"),
            )
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemTitleEquals("This QR code is not for an account")
            }
        }

    @Test
    fun unreadableSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.Unreadable
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemTitleEquals("mAuth cannot open this file")
            }
        }

    @Test
    fun noCodeSheetMessageIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    "mAuth cannot find a QR code in this image. " +
                        "Choose an image that shows the whole code, sharp and not cut off.",
                )
            }
        }

    @Test
    fun noCodeSheetChooseAnotherButtonIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun duplicateSheetTitleIsDisplayedWithTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemTitleEquals("GitHub is already in mAuth")
            }
        }

    @Test
    fun duplicateSheetTitleIsDisplayedWithoutTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingNameOnlyAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(nameOnlyText))
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemTitleEquals("octocat is already in mAuth")
            }
        }

    @Test
    fun duplicateSheetMessageIsDisplayedWithTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    "octocat from GitHub is already in your accounts. mAuth did not add it again.",
                )
            }
        }

    @Test
    fun duplicateSheetMessageIsDisplayedWithoutTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingNameOnlyAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(nameOnlyText))
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    "octocat is already in your accounts. mAuth did not add it again.",
                )
            }
        }

    @Test
    fun duplicateSheetCloseButtonIsDone() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())

                assertImageProblemCloseButtonTextEquals("Done")
            }
        }

    @Test
    fun noSheetIsDisplayedWithoutAProblem() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun closeClickRemovesTheSheet() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())
                assertImageProblemTitleEquals("No QR code in this image")

                clickImageProblemCloseButton()

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun chooseAnotherClickRemovesTheSheet() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(componentContext)

            with(AccountsPage) {
                setContent(component)
                component.onImagePicked(FakePickedImage())
                assertImageProblemTitleEquals("No QR code in this image")

                clickImageProblemChooseAnotherButton()

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun notificationTakesTheOnlyToastWhileTheImageIsRead() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    AccountsToast(
                        notification = AccountsNotification.EditComingSoon,
                        isImageReadingShown = true,
                    )
                }
            }

            AccountsPage.assertToastTextEquals("Editing accounts is coming soon")
        }
}
