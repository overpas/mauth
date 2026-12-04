package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class SearchAccountE2eTest {

    @Test
    fun foundAccountIsDisplayedAfterSearch() =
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
                AddManualPage.typeIssuer("Searchable")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave { AccountsPage.assertRootContainerIsDisplayed() }
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Type search text") {
                AccountsPage.typeSearch("searchable")
                AccountsPage.assertFirstAccountIsNotEmpty()
                AccountsPage.assertSearchClearButtonIsDisplayed()
            }

            step("Click clear search button") {
                AccountsPage.clickSearchClearButton {
                    AccountsPage.assertSearchClearButtonDoesNotExist()
                }
            }
        }
}
