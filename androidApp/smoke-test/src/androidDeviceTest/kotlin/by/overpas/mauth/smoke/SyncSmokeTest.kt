package by.overpas.mauth.smoke

import org.junit.Rule
import org.junit.Test

class SyncSmokeTest {

    @get:Rule
    val qaApp = QaAppRule()

    @Test
    fun syncScreenOpensFromMoreMenu() {
        val sut = AccountsPage
        QaApp.start()
        sut.clickMoreButton()

        sut.clickMoreMenuSyncItem()

        GoogleDriveSyncPage.assertIsDisplayed()
    }
}
