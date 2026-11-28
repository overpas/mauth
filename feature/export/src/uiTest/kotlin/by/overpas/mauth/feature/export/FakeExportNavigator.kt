package by.overpas.mauth.feature.export

class FakeExportNavigator : ExportNavigator {

    var closedCount: Int = 0
        private set

    override fun close() {
        closedCount++
    }
}
