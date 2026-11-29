package by.overpas.mauth.main

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowDependencies

internal class FakeMainFlowDependencies(
    override val mainFlowChildFactory: MainFlowChildFactory<Config> =
        FakeDefaultMainFlowChildFactory.create(),
) : MainFlowDependencies
