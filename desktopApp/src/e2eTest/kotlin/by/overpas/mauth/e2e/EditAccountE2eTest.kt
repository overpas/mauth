package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.edit.ui.EditAccountPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class EditAccountE2eTest {

    @Test
    fun accountIsEditedAndSaved(@TempDir appDataDir: Path) =
        runDesktopE2eTest(appDataDir) {
            val name = "edit-${System.currentTimeMillis()}@example.com"
            val change = "changed${System.currentTimeMillis()}"

            step("Click Add account button") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuManualItemIsDisplayed() }
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem {
                    AddManualPage.assertAddManualRootContainerIsDisplayed()
                }
            }

            step("Enter account data") {
                AddManualPage.typeName(name)
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Type search text") {
                AccountsPage.typeSearch(name)
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click first account") {
                AccountsPage.longClickFirstAccount()
                AccountsPage.assertEditMenuItemIsDisplayed()
            }

            step("Click Edit account menu item") {
                AccountsPage.clickEditMenuItem {
                    EditAccountPage.assertEditAccountRootContainerIsDisplayed()
                }
            }

            step("Change the name") {
                EditAccountPage.typeName(change)
                EditAccountPage.assertSaveButtonIsEnabled()
            }

            step("Click Save changes button") {
                EditAccountPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
            }

            step("Clear search text") {
                AccountsPage.clickSearchClearButton {
                    AccountsPage.assertSearchClearButtonDoesNotExist()
                }
            }

            step("Type changed name in search") {
                AccountsPage.typeSearch(change)
                AccountsPage.assertFirstAccountIsNotEmpty()
            }
        }
}
