package by.overpas.mauth.feature.add.scan.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.CAMERA_READ_TIMEOUT_MILLIS
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.add.scan.ScanComponent
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsNotSelected
import com.atiurin.ultron.extensions.assertIsSelected
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.withAssertion
import com.atiurin.ultron.extensions.withTimeout

object ScanPage {

    private val rootContainer = hasTestTag(ScanTags.ROOT_CONTAINER)
    private val closeButton = hasTestTag(ScanTags.CLOSE_BUTTON)
    private val title = hasTestTag(ScanTags.TITLE)
    private val torchButton = hasTestTag(ScanTags.TORCH_BUTTON)
    private val hint = hasTestTag(ScanTags.HINT)
    private val notice = hasTestTag(ScanTags.NOTICE)
    private val enterManuallyButton = hasTestTag(ScanTags.ENTER_MANUALLY_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: ScanComponent) {
        setContent {
            ScanUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
        waitForIdle()
    }

    fun assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertRootContainerDoesNotExistAfterCodeRead() {
        rootContainer.withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertDoesNotExist()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertTitleIsNotEmpty() {
        (title and textIsNotEmpty()).assertExists()
    }

    fun assertHintEquals(text: String) {
        hint.assertTextEquals(text)
    }

    fun clickCloseButton(assertion: () -> Unit = {}) {
        closeButton.withAssertion(block = assertion).click()
    }

    fun assertCloseButtonIsDisplayed() {
        closeButton.assertIsDisplayed()
    }

    fun clickTorchButton() {
        torchButton.click()
    }

    fun assertTorchButtonIsDisplayed() {
        torchButton.assertIsDisplayed()
    }

    fun assertTorchButtonDoesNotExist() {
        torchButton.assertDoesNotExist()
    }

    fun assertTorchButtonIsOn() {
        torchButton.assertIsSelected()
    }

    fun assertTorchButtonIsOff() {
        torchButton.assertIsNotSelected()
    }

    fun assertNoticeIsNotEmpty() {
        (notice and textIsNotEmpty()).withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertExists()
    }

    fun assertNoticeEquals(text: String) {
        notice.assertTextEquals(text)
    }

    fun clickEnterManuallyButton(assertion: () -> Unit = {}) {
        enterManuallyButton.withAssertion(block = assertion).click()
    }

    fun assertEnterManuallyButtonIsDisplayed() {
        enterManuallyButton.assertIsDisplayed()
    }
}
