package by.overpas.mauth.feature.add.scan

class FakeScanNavigator : ScanNavigator {

    val addedAccountIds: List<String>
        field = mutableListOf()

    var navigatedToAddManuallyCount: Int = 0
        private set

    var closedCount: Int = 0
        private set

    override fun onAccountAdded(accountId: String) {
        addedAccountIds += accountId
    }

    override fun navigateToAddManually() {
        navigatedToAddManuallyCount++
    }

    override fun close() {
        closedCount++
    }
}
