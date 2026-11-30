package by.overpas.mauth.feature.accounts

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountsNavigator : AccountsNavigator {

    private val navigatedToAddManually = MutableStateFlow(false)

    private val navigatedToScan = MutableStateFlow(false)

    private val navigatedToImport = MutableStateFlow(false)

    private val navigatedToExport = MutableStateFlow(false)

    private val navigatedToGoogleDriveSync = MutableStateFlow(false)

    private val navigatedToAppLock = MutableStateFlow(false)

    val isNavigateToAddManuallyCalled: Boolean
        get() = navigatedToAddManually.value

    val isNavigateToScanCalled: Boolean
        get() = navigatedToScan.value

    val isNavigateToImportCalled: Boolean
        get() = navigatedToImport.value

    val isNavigateToExportCalled: Boolean
        get() = navigatedToExport.value

    val isNavigateToGoogleDriveSyncCalled: Boolean
        get() = navigatedToGoogleDriveSync.value

    val isNavigateToAppLockSettingsCalled: Boolean
        get() = navigatedToAppLock.value

    var navigateToExportCount = 0
        private set

    override fun navigateToAddManually() {
        navigatedToAddManually.value = true
    }

    override fun navigateToScan() {
        navigatedToScan.value = true
    }

    override fun navigateToImport() {
        navigatedToImport.value = true
    }

    override fun navigateToExport() {
        navigateToExportCount++
        navigatedToExport.value = true
    }

    override fun navigateToGoogleDriveSync() {
        navigatedToGoogleDriveSync.value = true
    }

    override fun navigateToAppLockSettings() {
        navigatedToAppLock.value = true
    }
}
