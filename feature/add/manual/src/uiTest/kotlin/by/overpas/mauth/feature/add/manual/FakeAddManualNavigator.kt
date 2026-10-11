package by.overpas.mauth.feature.add.manual

class FakeAddManualNavigator : AddManualNavigator {

    var isNavigateBackCalled = false

    override fun navigateBack() {
        isNavigateBackCalled = true
    }
}
