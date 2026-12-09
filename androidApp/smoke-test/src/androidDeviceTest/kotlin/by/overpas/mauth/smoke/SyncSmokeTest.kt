package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class SyncSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun syncScreenOpensFromMoreMenu() {
        QaApp.start()
        AccountsPage.clickMoreButton()
        AccountsPage.clickMoreMenuSyncItem()
        GoogleDriveSyncPage.assertIsDisplayed()
    }
}
