package by.overpas.mauth.feature.accounts

interface AccountsNavigator {

    fun navigateToAddManually()

    fun navigateToScan()

    fun navigateToImport()

    fun navigateToEdit(accountId: String)

    fun navigateToExport()

    fun navigateToGoogleDriveSync()

    fun navigateToAppLockSettings()
}
