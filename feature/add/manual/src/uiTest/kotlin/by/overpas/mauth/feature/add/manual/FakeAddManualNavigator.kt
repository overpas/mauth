package by.overpas.mauth.feature.add.manual

class FakeAddManualNavigator : AddManualNavigator {

    var isNavigateToMainMenuCalled = false

    override fun navigateToMainMenu() {
        isNavigateToMainMenuCalled = true
    }
}
