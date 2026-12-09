package by.overpas.mauth.smoke

import by.overpas.mauth.feature.export.ui.ExportTags

object ExportWarningPage {

    fun assertIsDisplayed() {
        SmokeDevice.assertDisplayed(ExportTags.WARNING_TITLE)
    }

    fun clickConfirmButton() {
        SmokeDevice.click(ExportTags.WARNING_CONFIRM_BUTTON)
    }
}
