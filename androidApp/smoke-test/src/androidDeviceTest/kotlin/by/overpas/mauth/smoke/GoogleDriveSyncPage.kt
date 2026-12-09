package by.overpas.mauth.smoke

import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncTags

object GoogleDriveSyncPage {

    fun assertIsDisplayed() {
        SmokeDevice.assertDisplayed(GoogleDriveSyncTags.TITLE)
    }
}
