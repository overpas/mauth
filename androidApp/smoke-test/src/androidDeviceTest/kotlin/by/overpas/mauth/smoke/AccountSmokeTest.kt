package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class AccountSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun accountIsDisplayedAfterAppRestart() {
        QaApp.start()
        AccountsPage.clickAddButton()
        AccountsPage.clickAddMenuManualItem()
        AddManualPage.assertAddManualRootContainerIsDisplayed()

        AddManualPage.typeName("bob@example.com")
        AddManualPage.typeIssuer("Example")
        AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
        AddManualPage.clickSave()
        AccountsPage.assertFirstAccountIsNotEmpty()

        QaApp.forceStop()
        QaApp.start()
        AccountsPage.assertFirstAccountIsNotEmpty()
    }
}
