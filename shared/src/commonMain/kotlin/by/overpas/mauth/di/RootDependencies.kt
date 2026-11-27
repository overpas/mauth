package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.core.lock.AppLock

internal interface RootDependencies {

    val rootChildFactory: RootChildFactory<DefaultRootComponent.Config>

    val appLock: AppLock

    val lockChildBuilder: LockChildBuilder
}
