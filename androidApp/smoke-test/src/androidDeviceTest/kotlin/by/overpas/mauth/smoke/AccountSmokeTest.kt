package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class AccountSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun accountIsDisplayedAfterAppRestart() {
        val sut = QaApp
        sut.start()
        AccountsPage.clickAddButton()
        AccountsPage.clickAddMenuManualItem()
        AddManualPage.typeName("bob@example.com")
        AddManualPage.typeIssuer("Example")
        AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
        AddManualPage.clickSave()
        AccountsPage.waitForFirstAccount()

        sut.forceStop()
        sut.start()

        AccountsPage.assertFirstAccountIsNotEmpty()
    }
}
