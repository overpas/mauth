package by.overpas.mauth.feature.accounts

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountsNavigator : AccountsNavigator {

    private val navigatedToAddManually = MutableStateFlow(false)

    private val navigatedToScan = MutableStateFlow(false)

    private val navigatedToImport = MutableStateFlow(false)

    private val navigatedToGoogleDriveSync = MutableStateFlow(false)

    private val navigatedToAppLockSettings = MutableStateFlow(false)

    var navigateToExportCount = 0
        private set

    var navigatedToEditAccountId: String? = null
        private set

    val isNavigateToAddManuallyCalled: Boolean
        get() = navigatedToAddManually.value

    val isNavigateToScanCalled: Boolean
        get() = navigatedToScan.value

    val isNavigateToImportCalled: Boolean
        get() = navigatedToImport.value

    val isNavigateToExportCalled: Boolean
        get() = navigateToExportCount > 0

    val isNavigateToGoogleDriveSyncCalled: Boolean
        get() = navigatedToGoogleDriveSync.value

    val isNavigateToAppLockSettingsCalled: Boolean
        get() = navigatedToAppLockSettings.value

    override fun navigateToAddManually() {
        navigatedToAddManually.value = true
    }

    override fun navigateToScan() {
        navigatedToScan.value = true
    }

    override fun navigateToImport() {
        navigatedToImport.value = true
    }

    override fun navigateToEdit(accountId: String) {
        navigatedToEditAccountId = accountId
    }

    override fun navigateToExport() {
        navigateToExportCount++
    }

    override fun navigateToGoogleDriveSync() {
        navigatedToGoogleDriveSync.value = true
    }

    override fun navigateToAppLockSettings() {
        navigatedToAppLockSettings.value = true
    }
}
