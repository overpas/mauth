package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class GoogleDriveSyncE2eTest {

    @Test
    fun syncScreenOpensFromMoreMenu(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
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
