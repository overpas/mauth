package by.overpas.mauth.smoke

import by.overpas.mauth.feature.lock.ui.LockTags

object AppLockSettingsPage {

    fun assertIsDisplayed() {
        SmokeDevice.assertDisplayed(LockTags.SETTINGS_TITLE)
    }

    fun clickSwitch() {
        SmokeDevice.click(LockTags.SETTINGS_SWITCH)
    }

    fun assertSwitchIsOn() {
        SmokeDevice.assertChecked(LockTags.SETTINGS_SWITCH)
    }
}
