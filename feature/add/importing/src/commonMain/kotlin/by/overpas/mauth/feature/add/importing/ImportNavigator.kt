package by.overpas.mauth.feature.add.importing

interface ImportNavigator {

    fun close()

    fun navigateToScan()

    fun navigateToAddManually()

    fun onAccountsImported(count: Int)
}
