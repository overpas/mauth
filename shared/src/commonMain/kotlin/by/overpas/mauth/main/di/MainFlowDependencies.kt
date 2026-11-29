package by.overpas.mauth.main.di

import by.overpas.mauth.main.DefaultMainFlowComponent
import by.overpas.mauth.main.MainFlowChildFactory

internal interface MainFlowDependencies {

    val mainFlowChildFactory: MainFlowChildFactory<DefaultMainFlowComponent.Config>
}
