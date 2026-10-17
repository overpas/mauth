package by.overpas.mauth.feature.add.scan

interface ScanNavigator {

    fun onAccountAdded(accountId: String)

    fun navigateToAddManually()

    fun close()
}
