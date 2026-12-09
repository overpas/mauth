package by.overpas.mauth.smoke

import by.overpas.mauth.feature.accounts.ui.AccountsTags

object AccountsPage {

    fun assertRootContainerIsDisplayed() {
        SmokeDevice.assertDisplayed(AccountsTags.ROOT_CONTAINER)
    }

    fun waitForFirstAccount() {
        SmokeDevice.assertDisplayed(AccountsTags.account(0))
    }

    fun assertFirstAccountIsNotEmpty() {
        SmokeDevice.assertDisplayed(AccountsTags.account(0))
    }

    fun clickAddButton() {
        SmokeDevice.click(AccountsTags.ADD_BUTTON)
    }

    fun clickAddMenuManualItem() {
        SmokeDevice.click(AccountsTags.ADD_MENU_MANUAL_ITEM)
    }

    fun clickMoreButton() {
        SmokeDevice.click(AccountsTags.MORE_BUTTON)
    }

    fun clickMoreMenuExportItem() {
        SmokeDevice.click(AccountsTags.MORE_MENU_EXPORT_ITEM)
    }

    fun clickMoreMenuSyncItem() {
        SmokeDevice.click(AccountsTags.MORE_MENU_SYNC_ITEM)
    }

    fun clickMoreMenuAppLockItem() {
        SmokeDevice.click(AccountsTags.MORE_MENU_APP_LOCK_ITEM)
    }
}
