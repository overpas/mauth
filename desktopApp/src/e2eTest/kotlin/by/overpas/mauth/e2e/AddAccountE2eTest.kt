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
class AddAccountE2eTest {

    @Test
    fun accountCodeIsDisplayedAfterAccountIsAddedManually(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuManualItemIsDisplayed()
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Enter account data") {
                AddManualPage.typeName("alice@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Assert non-empty account is displayed") {
                AccountsPage.assertFirstAccountIsNotEmpty()
            }
        }

    @Test
    fun accountIsSavedAfterSecretErrorIsFixed(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuManualItemIsDisplayed()
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Enter name and issuer") {
                AddManualPage.typeName("erin@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.assertSaveButtonIsNotEnabled()
            }

            step("Enter secret with a bad character") {
                AddManualPage.typeSecret("jbsw y3dp ehpk 3pxp8")
                AddManualPage.assertSecretErrorIsDisplayed()
                AddManualPage.assertSaveButtonIsNotEnabled()
            }

            step("Remove the last character") {
                AddManualPage.removeLastCharacterOfSecret()
                AddManualPage.assertSecretErrorIsNotDisplayed()
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Assert non-empty account is displayed") {
                AccountsPage.assertFirstAccountIsNotEmpty()
            }
        }
}
