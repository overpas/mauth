package by.overpas.mauth.smoke

import by.overpas.mauth.feature.export.ui.ExportTags

object ExportChoosePage {

    fun assertIsDisplayed() {
        SmokeDevice.assertDisplayed(ExportTags.CHOOSE_ROOT_CONTAINER)
    }

    fun clickShowButton() {
        SmokeDevice.click(ExportTags.CHOOSE_SHOW_BUTTON)
    }
}
