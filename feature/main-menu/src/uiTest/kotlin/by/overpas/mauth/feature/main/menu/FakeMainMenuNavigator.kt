package by.overpas.mauth.feature.main.menu

internal class FakeMainMenuNavigator : MainMenuNavigator {

    var isNavigateToAddManuallyCalled = false

    override fun navigateToAddManually() {
        isNavigateToAddManuallyCalled = true
    }
}
