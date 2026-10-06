package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.otp.OtpComponent
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.longClick

object OtpPage {

    private val firstOtp = hasTestTag(OtpTags.code(0))
    private val deleteMenuItem = hasTestTag(OtpTags.DELETE_MENU_ITEM)
    private val deleteConfirmButton = hasTestTag(OtpTags.DELETE_CONFIRM_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: OtpComponent) {
        setContent {
            OtpUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertFirstOtpEquals(value: String) {
        firstOtp
            .assertIsDisplayed()
            .assertTextEquals(value)
    }

    fun assertFirstOtpIsNotEmpty() {
        (firstOtp and textIsNotEmpty()).assertExists()
    }

    fun longClickFirstOtp() {
        firstOtp.longClick()
    }

    fun clickDeleteMenuItem() {
        deleteMenuItem.click()
    }

    fun assertDeleteMenuItemIsDisplayed() {
        deleteMenuItem.assertIsDisplayed()
    }

    fun clickDeleteConfirmButton() {
        deleteConfirmButton.click()
    }

    fun assertDeleteConfirmButtonIsDisplayed() {
        deleteConfirmButton.assertIsDisplayed()
    }

    fun assertDeleteConfirmButtonDoesNotExist() {
        deleteConfirmButton.assertDoesNotExist()
    }
}
