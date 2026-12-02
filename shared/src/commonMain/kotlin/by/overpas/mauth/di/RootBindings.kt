package by.overpas.mauth.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.lock.RootLockStore
import by.overpas.mauth.lock.handlers.ObserveAppLockHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias RootLockActionHandler = ActionHandler<
    RootLockStore.State,
    RootLockStore.Message,
    RootLockStore.Action,
    Nothing,
    RootLockStore.Action,
    >

@BindingContainer
internal interface RootBindings {

    @Binds
    @IntoMap
    @ClassKey(RootLockStore.Action.ObserveAppLock::class)
    val ObserveAppLockHandler.bind: RootLockActionHandler
}
