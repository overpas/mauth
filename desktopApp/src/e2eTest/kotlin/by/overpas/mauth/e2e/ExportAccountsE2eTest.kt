package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.export.ui.ExportPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class ExportAccountsE2eTest {

    @Test
    fun transferCodeShowsAfterWarning(@TempDir appDataDir: Path) =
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
                AddManualPage.typeName("bob@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave()
                AccountsPage.assertRootContainerIsDisplayed()
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Click More button") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuExportItemIsDisplayed()
            }

            step("Click Export accounts") {
                AccountsPage.clickMoreMenuExportItem()
                ExportPage.assertPickIsDisplayed()
            }

            step("Click Transfer codes") {
                ExportPage.clickPickCodesItem()
                ExportPage.assertChooseIsDisplayed()
            }

            step("Click the show codes button") {
                ExportPage.clickChooseShowButton()
                ExportPage.assertWarningIsDisplayed()
            }

            step("Click Show codes") {
                ExportPage.clickWarningConfirmButton()
                ExportPage.assertCodesQrIsDisplayed()
            }
        }
}
