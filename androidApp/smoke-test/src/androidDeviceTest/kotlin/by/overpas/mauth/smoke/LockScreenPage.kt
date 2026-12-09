package by.overpas.mauth.smoke

import by.overpas.mauth.feature.lock.ui.LockTags

object LockScreenPage {

    fun clickUnlockButton() {
        SmokeDevice.click(LockTags.SCREEN_UNLOCK_BUTTON)
    }
}
