package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.edit.ui.EditAccountPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class EditAccountStubE2eTest {

    @Test
    fun comingSoonMessageIsDisplayedAfterEditIsPicked() =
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
                AddManualPage.typeName("carol@example.com")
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
                AccountsPage.assertEditMenuItemIsDisplayed()
            }

            step("Click Edit account menu item") {
                AccountsPage.clickEditMenuItem {
                    EditAccountPage.assertEditAccountRootContainerIsDisplayed()
                }
            }
        }
}
