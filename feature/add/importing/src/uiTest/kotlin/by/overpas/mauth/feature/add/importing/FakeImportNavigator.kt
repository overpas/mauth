package by.overpas.mauth.feature.add.importing

class FakeImportNavigator : ImportNavigator {

    var closedCount: Int = 0
        private set

    var navigatedToScanCount: Int = 0
        private set

    var navigatedToAddManuallyCount: Int = 0
        private set

    override fun close() {
        closedCount++
    }

    override fun navigateToScan() {
        navigatedToScanCount++
    }

    override fun navigateToAddManually() {
        navigatedToAddManuallyCount++
    }
}
