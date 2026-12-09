package by.overpas.mauth.smoke

import by.overpas.mauth.feature.lock.ui.LockTags

object LockScreenPage {

    fun assertUnlockButtonIsDisplayed() {
        SmokeDevice.assertDisplayed(LockTags.SCREEN_UNLOCK_BUTTON)
    }

    fun clickUnlockButton() {
        SmokeDevice.click(LockTags.SCREEN_UNLOCK_BUTTON)
    }
}
