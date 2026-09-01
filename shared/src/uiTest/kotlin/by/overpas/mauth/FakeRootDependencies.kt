package by.overpas.mauth

import by.overpas.mauth.di.RootDependencies

internal class FakeRootDependencies(
    override val rootChildFactory: RootChildFactory<DefaultRootComponent.Config> =
        FakeDefaultRootChildFactory.create(),
) : RootDependencies
