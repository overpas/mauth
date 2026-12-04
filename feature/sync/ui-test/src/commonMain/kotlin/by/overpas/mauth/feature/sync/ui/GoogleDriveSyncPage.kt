package by.overpas.mauth.feature.sync.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.withAssertion

object GoogleDriveSyncPage {

    private val backButton = hasTestTag(GoogleDriveSyncTags.BACK_BUTTON)
    private val title = hasTestTag(GoogleDriveSyncTags.TITLE)
    private val intro = hasTestTag(GoogleDriveSyncTags.INTRO)
    private val switch = hasTestTag(GoogleDriveSyncTags.SWITCH)
    private val notice = hasTestTag(GoogleDriveSyncTags.NOTICE)
    private val email = hasTestTag(GoogleDriveSyncTags.EMAIL)
    private val status = hasTestTag(GoogleDriveSyncTags.STATUS)
    private val error = hasTestTag(GoogleDriveSyncTags.ERROR)
    private val lastGoodSync = hasTestTag(GoogleDriveSyncTags.LAST_GOOD_SYNC)
    private val signInAgainButton = hasTestTag(GoogleDriveSyncTags.SIGN_IN_AGAIN_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(screen: GoogleDriveSyncScreen) {
        setContent {
            GoogleDriveSyncUi(component = screen.component, modifier = Modifier)
        }
    }

    fun assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    fun clickBackButton(assertion: () -> Unit = {}) {
        backButton.withAssertion(block = assertion).click()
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

    fun clickSwitch() {
        switch.click()
    }

    fun assertSwitchIsOff() {
        switch.assertMatches(isOff())
    }

    fun assertSwitchIsOn() {
        switch.assertMatches(isOn())
    }

    fun assertNoticeEquals(text: String) {
        notice.assertTextEquals(text)
    }

    fun assertNoticeDoesNotExist() {
        notice.assertDoesNotExist()
    }

    fun assertEmailEquals(text: String) {
        email.assertTextEquals(text)
    }

    fun assertEmailDoesNotExist() {
        email.assertDoesNotExist()
    }

    fun assertStatusEquals(text: String) {
        status.assertTextEquals(text)
    }

    fun assertStatusDoesNotExist() {
        status.assertDoesNotExist()
    }

    fun assertErrorEquals(text: String) {
        error.assertTextEquals(text)
    }

    fun assertErrorDoesNotExist() {
        error.assertDoesNotExist()
    }

    fun assertLastGoodSyncEquals(text: String) {
        lastGoodSync.assertTextEquals(text)
    }

    fun assertLastGoodSyncDoesNotExist() {
        lastGoodSync.assertDoesNotExist()
    }

    fun assertSignInAgainButtonTextEquals(text: String) {
        signInAgainButton.assertTextEquals(text)
    }

    fun assertSignInAgainButtonDoesNotExist() {
        signInAgainButton.assertDoesNotExist()
    }

    fun clickSignInAgainButton() {
        signInAgainButton.click()
    }
}
