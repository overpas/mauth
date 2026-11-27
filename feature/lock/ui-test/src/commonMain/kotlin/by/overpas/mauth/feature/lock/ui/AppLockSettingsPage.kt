package by.overpas.mauth.feature.lock.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import by.overpas.mauth.core.lock.prompt.RememberDeviceAuthPrompt
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.ui.settings.AppLockSettingsUi
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click

object AppLockSettingsPage {

    private val backButton = hasTestTag(LockTags.SETTINGS_BACK_BUTTON)
    private val title = hasTestTag(LockTags.SETTINGS_TITLE)
    private val intro = hasTestTag(LockTags.SETTINGS_INTRO)
    private val switch = hasTestTag(LockTags.SETTINGS_SWITCH)
    private val notice = hasTestTag(LockTags.SETTINGS_NOTICE)
    private val openSettingsButton = hasTestTag(LockTags.SETTINGS_OPEN_SETTINGS_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        component: AppLockSettingsComponent,
        rememberPrompt: RememberDeviceAuthPrompt,
    ) {
        setContent {
            AppLockSettingsUi(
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

    fun clickBackButton() {
        backButton.click()
    }

    fun assertBackButtonDescriptionEquals(text: String) {
        backButton.assertContentDescriptionEquals(text)
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertIntroEquals(text: String) {
        intro.assertTextEquals(text)
    }

    fun assertIntroIsNotEmpty() {
        (intro and textIsNotEmpty()).assertExists()
    }

    fun clickSwitch() {
        switch.click()
    }

    fun assertSwitchIsOff() {
        switch.assertMatches(isOff())
    }

    fun assertSwitchIsOn() {
        switch.assertMatches(isOn())
    }

    fun assertSwitchIsEnabled() {
        switch.assertMatches(isEnabled())
    }

    fun assertSwitchIsNotEnabled() {
        switch.assertMatches(isNotEnabled())
    }

    fun assertNoticeEquals(text: String) {
        notice.assertTextEquals(text)
    }

    fun assertNoticeIsNotEmpty() {
        (notice and textIsNotEmpty()).assertExists()
    }

    fun assertOpenSettingsButtonIsNotEmpty() {
        (openSettingsButton and textIsNotEmpty()).assertExists()
    }

    fun assertNoticeDoesNotExist() {
        notice.assertDoesNotExist()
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
