package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.feature.main.menu.di.MainMenuRootDependencies

internal class FakeMainMenuRootDependencies(override val navigator: MainMenuNavigator = FakeMainMenuNavigator()) :
    MainMenuRootDependencies
