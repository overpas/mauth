package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class ExportSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun transferCodeShowsAfterWarning() {
        QaApp.start()
        AccountsPage.clickAddButton()
        AccountsPage.clickAddMenuManualItem()
        AddManualPage.assertAddManualRootContainerIsDisplayed()

        AddManualPage.typeName("bob@example.com")
        AddManualPage.typeIssuer("Example")
        AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
        AddManualPage.clickSave()
        AccountsPage.assertFirstAccountIsNotEmpty()

        AccountsPage.clickMoreButton()
        AccountsPage.clickMoreMenuExportItem()
        ExportPickPage.assertIsDisplayed()

        ExportPickPage.clickCodesItem()
        ExportChoosePage.assertIsDisplayed()

        ExportChoosePage.clickShowButton()
        ExportWarningPage.assertIsDisplayed()

        ExportWarningPage.clickConfirmButton()
        ExportCodesPage.assertQrIsDisplayed()
    }
}
