package by.overpas.mauth.feature.add.scan

class FakeScanNavigator : ScanNavigator {

    var navigatedToAddManuallyCount: Int = 0
        private set

    var closedCount: Int = 0
        private set

    override fun navigateToAddManually() {
        navigatedToAddManuallyCount++
    }

    override fun close() {
        closedCount++
    }
}
