package by.overpas.notes.di

import by.overpas.notes.DefaultRootComponent
import by.overpas.notes.RootChildFactory
import by.overpas.notes.RootSheetChildFactory

internal interface RootDependencies {

    val rootChildFactory: RootChildFactory<DefaultRootComponent.Config>

    val rootSheetChildFactory: RootSheetChildFactory
}
