package by.overpas.mauth.smoke

import by.overpas.mauth.feature.export.ui.ExportTags

object ExportPickPage {

    fun assertIsDisplayed() {
        SmokeDevice.assertDisplayed(ExportTags.PICK_ROOT_CONTAINER)
    }

    fun clickCodesItem() {
        SmokeDevice.click(ExportTags.PICK_CODES_ITEM)
    }
}
