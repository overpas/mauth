package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class RemoveAccountE2eTest {

    @Test
    fun removeConfirmationClosesAfterAccountIsRemoved() =
        runE2eTest<MainActivity> {
            step("Click Add account button") {
                AccountsPage.clickAddButton { AccountsPage.assertAddMenuManualItemIsDisplayed() }
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem {
                    AddManualPage.assertAddManualRootContainerIsDisplayed()
                }
            }

            step("Enter account data") {
                AddManualPage.typeName("bob@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Long click first account") {
                AccountsPage.longClickFirstAccount()
                AccountsPage.assertRemoveMenuItemIsDisplayed()
            }

            step("Click Remove from mAuth menu item") {
                AccountsPage.clickRemoveMenuItem {
                    AccountsPage.assertRemoveConfirmButtonIsDisplayed()
                }
            }

            step("Click Remove from mAuth confirm button") {
                AccountsPage.clickRemoveConfirmButton {
                    AccountsPage.assertRemoveConfirmButtonDoesNotExist()
                }
            }
        }
}
