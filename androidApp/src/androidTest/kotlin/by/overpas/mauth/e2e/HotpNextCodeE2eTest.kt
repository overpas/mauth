package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class HotpNextCodeE2eTest {

    @Test
    fun menuClosesAfterNextCodeIsGenerated() =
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
                AddManualPage.typeName("dave@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.clickAdditionalProperties()
                AddManualPage.clickHotpType()
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertHotpAccountIsNotEmpty()
            }

            step("Long click counter based account") {
                AccountsPage.longClickHotpAccount()
                AccountsPage.assertNextCodeMenuItemIsDisplayed()
            }

            step("Click Next code menu item") {
                AccountsPage.clickNextCodeMenuItem {
                    AccountsPage.assertNextCodeMenuItemDoesNotExist()
                }
            }

            step("Assert non-empty account is displayed") {
                AccountsPage.assertHotpAccountIsNotEmpty()
            }
        }
}
