package by.overpas.mauth.di

import by.overpas.mauth.RootChildFactory

internal interface RootDependencies {

    val rootChildFactory: RootChildFactory<Any>
}
