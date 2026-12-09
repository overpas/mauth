package by.overpas.mauth.smoke

import by.overpas.mauth.feature.lock.ui.LockTags

object AppLockSettingsPage {

    fun clickSwitch() {
        SmokeDevice.click(LockTags.SETTINGS_SWITCH)
    }

    fun waitForSwitchOn() {
        SmokeDevice.assertChecked(LockTags.SETTINGS_SWITCH, isChecked = true)
    }
}
