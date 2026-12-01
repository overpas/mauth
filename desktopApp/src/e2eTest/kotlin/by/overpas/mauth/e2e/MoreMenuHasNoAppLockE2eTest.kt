package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

@OptIn(ExperimentalTestApi::class)
class MoreMenuHasNoAppLockE2eTest {

    @Test
    fun moreMenuHasNoAppLock(@TempDir appDataDir: Path) =
        runE2eTest(content = { DesktopApp(appDataDir) }) {
            step("Click More button") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuSyncItemIsDisplayed()
            }

            step("Check the menu") {
                AccountsPage.assertMoreMenuAppLockItemDoesNotExist()
                AccountsPage.assertMoreMenuSyncItemIsDisplayed()
            }
        }
}
