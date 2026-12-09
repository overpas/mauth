package by.overpas.mauth.smoke

import by.overpas.mauth.feature.export.ui.ExportTags

object ExportCodesPage {

    fun assertQrIsDisplayed() {
        SmokeDevice.assertDisplayed(ExportTags.CODES_QR)
    }
}
