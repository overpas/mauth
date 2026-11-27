package by.overpas.mauth.feature.lock.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.lock.ui.unlock.LockScreenUi
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click

object LockScreenPage {

    private val rootContainer = hasTestTag(LockTags.SCREEN_ROOT_CONTAINER)
    private val name = hasTestTag(LockTags.SCREEN_NAME)
    private val title = hasTestTag(LockTags.SCREEN_TITLE)
    private val text = hasTestTag(LockTags.SCREEN_TEXT)
    private val unlockButton = hasTestTag(LockTags.SCREEN_UNLOCK_BUTTON)
    private val openSettingsButton = hasTestTag(LockTags.SCREEN_OPEN_SETTINGS_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: LockScreenComponent,
        rememberPrompt: @Composable (
            onResult: (DeviceAuthResult) -> Unit,
        ) -> (title: String) -> Unit,
    ) {
        setContent {
            LockScreenUi(
                component = component,
                modifier = Modifier,
                rememberPrompt = rememberPrompt,
            )
        }
        waitForIdle()
    }

    fun assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    fun assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertNameEquals(text: String) {
        name.assertTextEquals(text)
    }

    fun assertNameDoesNotExist() {
        name.assertDoesNotExist()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertTextEquals(text: String) {
        this.text.assertTextEquals(text)
    }

    fun assertUnlockButtonTextEquals(text: String) {
        unlockButton.assertTextEquals(text)
    }

    fun assertUnlockButtonIsDisplayed() {
        unlockButton.assertIsDisplayed()
    }

    fun assertUnlockButtonDoesNotExist() {
        unlockButton.assertDoesNotExist()
    }

    fun clickUnlockButton() {
        unlockButton.click()
    }

    fun assertOpenSettingsButtonTextEquals(text: String) {
        openSettingsButton.assertTextEquals(text)
    }

    fun assertOpenSettingsButtonDoesNotExist() {
        openSettingsButton.assertDoesNotExist()
    }

    fun clickOpenSettingsButton() {
        openSettingsButton.click()
    }
}
