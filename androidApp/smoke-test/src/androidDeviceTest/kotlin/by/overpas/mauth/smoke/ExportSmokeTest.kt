package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class ExportSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun transferCodeShowsAfterWarning() {
        val sut = ExportWarningPage
        QaApp.start()
        AccountsPage.clickAddButton()
        AccountsPage.clickAddMenuManualItem()
        AddManualPage.typeName("bob@example.com")
        AddManualPage.typeIssuer("Example")
        AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
        AddManualPage.clickSave()
        AccountsPage.waitForFirstAccount()
        AccountsPage.clickMoreButton()
        AccountsPage.clickMoreMenuExportItem()
        ExportPickPage.clickCodesItem()
        ExportChoosePage.clickShowButton()

        sut.clickConfirmButton()

        ExportCodesPage.assertQrIsDisplayed()
    }
}
