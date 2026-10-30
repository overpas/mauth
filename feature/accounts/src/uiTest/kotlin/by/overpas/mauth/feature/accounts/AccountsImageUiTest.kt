package by.overpas.mauth.feature.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.image.ImageProblem
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AccountsImageUiTest : ComposeUiTestBase() {

    private val componentContext = DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED))

    @Test
    fun imageMenuItemIsDisplayedAfterAClickOnTheAddButton() =
        runUltronUiTest {
            val component = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(cameraAccess = FakeCameraAccess(isSupported = true)),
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
                    dependencies = FakeAccountsAppDependencies(cameraAccess = FakeCameraAccess(isSupported = true)),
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
                    dependencies = FakeAccountsAppDependencies(cameraAccess = FakeCameraAccess(isSupported = false)),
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
                    dependencies = FakeAccountsAppDependencies(cameraAccess = FakeCameraAccess(isSupported = false)),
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
                    dependencies = FakeAccountsAppDependencies(cameraAccess = FakeCameraAccess(isSupported = false)),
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
    fun imageMenuItemClickIsReported() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, isAddMenuOpen = true),
            )
            val expected = 1

            with(AccountsPage) {
                setContent(component)

                clickAddMenuImageItem()
                val actual = component.chooseImageClickCount

                assertEquals(expected, actual)
            }
        }

    @Test
    fun readingMessageIsDisplayedWhileTheReadingIsShown() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, isImageReadingShown = true),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageReadingTextEquals("Reading the image…")
            }
        }

    @Test
    fun readingMessageIsHiddenWhenTheReadingIsNotShown() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, isImageReadingShown = false),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageReadingDoesNotExist()
            }
        }

    @Test
    fun noCodeSheetIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.NoCode),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("No QR code in this image")
                assertImageProblemMessageEquals(
                    "mAuth cannot find a QR code in this image. " +
                        "Choose an image that shows the whole code, sharp and not cut off.",
                )
                assertImageProblemCloseButtonTextEquals("Cancel")
                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun notAnAccountSheetIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.NotAnAccount),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("This QR code is not for an account")
                assertImageProblemMessageEquals(
                    "Choose an image of the QR code that the site shows when you turn on two-factor sign-in.",
                )
                assertImageProblemCloseButtonTextEquals("Cancel")
                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun duplicateSheetWithAnIssuerIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(
                    items = emptyList(),
                    isLoaded = true,
                    imageProblem = ImageProblem.Duplicate(issuer = "GitHub", name = "octocat"),
                ),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("GitHub is already in mAuth")
                assertImageProblemMessageEquals(
                    "octocat from GitHub is already in your accounts. mAuth did not add it again.",
                )
                assertImageProblemCloseButtonTextEquals("Done")
                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun duplicateSheetWithoutAnIssuerIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(
                    items = emptyList(),
                    isLoaded = true,
                    imageProblem = ImageProblem.Duplicate(issuer = null, name = "octocat"),
                ),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("octocat is already in mAuth")
                assertImageProblemMessageEquals("octocat is already in your accounts. mAuth did not add it again.")
                assertImageProblemCloseButtonTextEquals("Done")
            }
        }

    @Test
    fun unreadableSheetIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.Unreadable),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("mAuth cannot open this file")
                assertImageProblemMessageEquals("Choose a PNG, JPEG or WebP image.")
                assertImageProblemCloseButtonTextEquals("Cancel")
                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun saveFailedSheetIsDisplayed() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.SaveFailed),
            )

            with(AccountsPage) {
                setContent(component)

                assertImageProblemTitleEquals("Couldn't save this account")
                assertImageProblemMessageEquals("Try again, or choose another image.")
                assertImageProblemCloseButtonTextEquals("Cancel")
                assertImageProblemChooseAnotherButtonTextEquals("Choose another image")
            }
        }

    @Test
    fun noSheetIsDisplayedWithoutAProblem() =
        runUltronUiTest {
            val component = FakeAccountsComponent(AccountsState(items = emptyList(), isLoaded = true))

            with(AccountsPage) {
                setContent(component)

                assertImageProblemDoesNotExist()
            }
        }

    @Test
    fun chooseAnotherClickIsReported() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.NoCode),
            )
            val expected = 1

            with(AccountsPage) {
                setContent(component)

                clickImageProblemChooseAnotherButton()
                val actual = component.chooseAnotherImageClickCount

                assertEquals(expected, actual)
            }
        }

    @Test
    fun closeClickIsReported() =
        runUltronUiTest {
            val component = FakeAccountsComponent(
                AccountsState(items = emptyList(), isLoaded = true, imageProblem = ImageProblem.NoCode),
            )
            val expected = 1

            with(AccountsPage) {
                setContent(component)

                clickImageProblemCloseButton()
                val actual = component.imageProblemDismissCount

                assertEquals(expected, actual)
            }
        }
}
