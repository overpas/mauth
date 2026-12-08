package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.FlatbirdToast
import by.overpas.mauth.core.design.ui.FlatbirdToastIcon
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_add_menu_image_label
import by.overpas.mauth.core.strings.accounts_image_choose_another_label
import by.overpas.mauth.core.strings.accounts_image_done_label
import by.overpas.mauth.core.strings.accounts_image_duplicate_message
import by.overpas.mauth.core.strings.accounts_image_duplicate_name_message
import by.overpas.mauth.core.strings.accounts_image_duplicate_title
import by.overpas.mauth.core.strings.accounts_image_no_code_message
import by.overpas.mauth.core.strings.accounts_image_no_code_title
import by.overpas.mauth.core.strings.accounts_image_not_account_title
import by.overpas.mauth.core.strings.accounts_image_reading_label
import by.overpas.mauth.core.strings.accounts_image_unreadable_title
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import by.overpas.mauth.feature.accounts.ui.AccountsToasts
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CompletableDeferred
import org.jetbrains.compose.resources.getString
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
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddMenuImageItemTextEquals(
                    getString(Res.string.accounts_add_menu_image_label),
                )
            }
        }

    @Test
    fun menuItemsAreOrderedFromTopToBottomOnPhones() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = true),
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                assertAddMenuImageItemIsDisplayed()

                assertAddMenuItemsAreInOrder()
            }
        }

    @Test
    fun desktopMenuHasTheManualAndTheImageItems() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = false),
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()

                assertAddMenuManualItemIsDisplayed()
                assertAddMenuImageItemIsDisplayed()
            }
        }

    @Test
    fun desktopMenuHasNoScanItem() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = false),
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                clickAddButton()
                assertAddMenuImageItemIsDisplayed()

                assertAddMenuScanItemDoesNotExist()
            }
        }

    @Test
    fun desktopMenuHasNoImportItem() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(isSupported = false),
                    ),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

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
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                clickAddButton()

                clickAddMenuImageItem()

                assertAddMenuImageItemDoesNotExist()
            }
        }

    @Test
    fun imageMenuItemClickLaunchesThePickerOnce() =
        runUltronUiTest {
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(),
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)
            val launches = mutableListOf<Unit>()

            with(AccountsPage) {
                setContent(screen, onImagePickerLaunch = { launches.add(Unit) })
                clickAddButton()

                clickAddMenuImageItem()

                waitUntil { launches.size == 1 && !screen.image.state.value.isPickerRequested }
            }
        }

    @Test
    fun readingMessageIsDisplayedWhileTheImageIsRead() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            dependencies.qrImageReader.gate = CompletableDeferred()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                screen.image.onPicked(FakePickedImage())

                assertImageReadingTextEquals(getString(Res.string.accounts_image_reading_label))
            }
        }

    @Test
    fun readingMessageIsHiddenWithoutAReading() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertImageReadingDoesNotExist()
            }
        }

    @Test
    fun noCodeSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemTitleEquals(getString(Res.string.accounts_image_no_code_title))
            }
        }

    @Test
    fun notAnAccountSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.Codes(
                listOf("https://example.com"),
            )
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemTitleEquals(
                    getString(Res.string.accounts_image_not_account_title),
                )
            }
        }

    @Test
    fun unreadableSheetTitleIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.Unreadable
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemTitleEquals(getString(Res.string.accounts_image_unreadable_title))
            }
        }

    @Test
    fun noCodeSheetMessageIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    getString(Res.string.accounts_image_no_code_message),
                )
            }
        }

    @Test
    fun noCodeSheetChooseAnotherButtonIsDisplayed() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemChooseAnotherButtonTextEquals(
                    getString(Res.string.accounts_image_choose_another_label),
                )
            }
        }

    @Test
    fun duplicateSheetTitleIsDisplayedWithTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemTitleEquals(
                    getString(Res.string.accounts_image_duplicate_title, "GitHub"),
                )
            }
        }

    @Test
    fun duplicateSheetTitleIsDisplayedWithoutTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingNameOnlyAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(nameOnlyText))
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemTitleEquals(
                    getString(Res.string.accounts_image_duplicate_title, "octocat"),
                )
            }
        }

    @Test
    fun duplicateSheetMessageIsDisplayedWithTheIssuer() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies(
                otpDb = FakeOtpDb(listOf(existingAccount)),
            )
            dependencies.qrImageReader.result = QrImageReadResult.Codes(listOf(githubText))
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    getString(Res.string.accounts_image_duplicate_message, "octocat", "GitHub"),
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
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemMessageEquals(
                    getString(Res.string.accounts_image_duplicate_name_message, "octocat"),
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
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())

                assertImageProblemCloseButtonTextEquals(
                    getString(Res.string.accounts_image_done_label),
                )
            }
        }

    @Test
    fun noSheetIsDisplayedWithoutAProblem() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun closeClickRemovesTheSheet() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())
                assertImageProblemTitleEquals(getString(Res.string.accounts_image_no_code_title))

                clickImageProblemCloseButton()

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun chooseAnotherClickRemovesTheSheet() =
        runUltronUiTest {
            val dependencies = FakeAccountsAppDependencies()
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    flowDependencies = FakeAccountsFlowDependencies(),
                )
            val screen = AccountsScreenFactory(graph).create(componentContext)

            with(AccountsPage) {
                setContent(screen)
                screen.image.onPicked(FakePickedImage())
                assertImageProblemTitleEquals(getString(Res.string.accounts_image_no_code_title))

                clickImageProblemChooseAnotherButton()

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun notificationTakesTheOnlyToastWhileTheImageIsRead() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    AccountsToasts(
                        notification = AccountsNotification.CodeCopied("GitHub"),
                        status = { statusModifier ->
                            FlatbirdToast(
                                text = "Reading the image",
                                modifier = statusModifier,
                                icon = FlatbirdToastIcon.Progress,
                                testTag = AccountsTags.IMAGE_READING,
                            )
                        },
                    )
                }
            }

            AccountsPage.assertImageReadingDoesNotExist()
        }
}
