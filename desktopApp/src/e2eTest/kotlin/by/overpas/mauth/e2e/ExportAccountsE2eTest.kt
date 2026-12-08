package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.export.ui.ExportChoosePage
import by.overpas.mauth.feature.export.ui.ExportCodesPage
import by.overpas.mauth.feature.export.ui.ExportPickPage
import by.overpas.mauth.feature.export.ui.ExportWarningPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class ExportAccountsE2eTest {

    @Test
    fun transferCodeShowsAfterWarning(@TempDir appDataDir: Path) =
        runDesktopE2eTest(appDataDir) {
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

            step("Click More button") {
                AccountsPage.clickMoreButton { AccountsPage.assertMoreMenuExportItemIsDisplayed() }
            }

            step("Click Export accounts") {
                AccountsPage.clickMoreMenuExportItem { ExportPickPage.assertIsDisplayed() }
            }

            step("Click Transfer codes") {
                ExportPickPage.clickCodesItem { ExportChoosePage.assertIsDisplayed() }
            }

            step("Click the show codes button") {
                ExportChoosePage.clickShowButton { ExportWarningPage.assertIsDisplayed() }
            }

            step("Click Show codes") {
                ExportWarningPage.clickConfirmButton { ExportCodesPage.assertQrIsDisplayed() }
            }
        }

    @Test
    fun singleCodeShowsAfterWarning(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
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

            step("Click More button") {
                AccountsPage.clickMoreButton { AccountsPage.assertMoreMenuExportItemIsDisplayed() }
            }

            step("Click Export accounts") {
                AccountsPage.clickMoreMenuExportItem { ExportPickPage.assertIsDisplayed() }
            }

            step("Click One QR code per account") {
                ExportPickPage.clickSingleItem { ExportChoosePage.assertIsDisplayed() }
            }

            step("Click the show codes button") {
                ExportChoosePage.clickShowButton { ExportWarningPage.assertIsDisplayed() }
            }

            step("Click Show codes") {
                ExportWarningPage.clickConfirmButton { ExportCodesPage.assertQrIsDisplayed() }
            }
        }
}
