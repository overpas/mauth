package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class AddMenuE2eTest {

    @Test
    fun addMenuClosesOnEscape(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImageItemIsDisplayed()
            }

            step("Press Escape") {
                AccountsPage.pressEscape()
                AccountsPage.assertAddMenuImageItemDoesNotExist()
            }
        }

    @Test
    fun addMenuClosesOnEscapeAfterAFocusedFieldIsLeft(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuManualItemIsDisplayed()
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Focus the name field") {
                AddManualPage.typeName("alice@example.com")
                AddManualPage.assertNameEquals("alice@example.com")
            }

            step("Click back") {
                AddManualPage.clickBack()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Assert Escape handler has focus") {
                EscapeAsBackPage.assertIsFocused()
            }

            step("Click Add account button again") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuImageItemIsDisplayed()
            }

            step("Press Escape") {
                AccountsPage.pressEscape()
                AccountsPage.assertAddMenuImageItemDoesNotExist()
            }
        }

    @Test
    fun manualScreenClosesOnEscape(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuManualItemIsDisplayed()
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Press Escape") {
                AddManualPage.pressEscape()
                AccountsPage.assertRootContainerIsDisplayed()
            }
        }
}
