package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class GoogleDriveSyncE2eTest {

    @Test
    fun syncScreenOpensFromMoreMenu() =
        runE2eTest<MainActivity> {
            step("Click More button") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuSyncItemIsDisplayed()
            }

            step("Click Google Drive sync") {
                AccountsPage.clickMoreMenuSyncItem()
                GoogleDriveSyncPage.assertIsDisplayed()
                GoogleDriveSyncPage.assertSwitchIsOff()
            }

            step("Click Back button") {
                GoogleDriveSyncPage.clickBackButton()
                AccountsPage.assertRootContainerIsDisplayed()
            }
        }
}
