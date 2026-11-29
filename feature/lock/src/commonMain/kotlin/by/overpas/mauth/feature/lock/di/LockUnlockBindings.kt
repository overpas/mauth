package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.lock.DefaultLockScreenComponent
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore
import by.overpas.mauth.feature.lock.unlock.handlers.CheckScreenLockHandler
import by.overpas.mauth.feature.lock.unlock.handlers.ObserveAppLockHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnOpenSettingsClickHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnPromptResultHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnStartHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnUnlockClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias UnlockIntentHandler = IntentHandler<
    LockScreenStore.State,
    LockScreenStore.Message,
    LockScreenStore.Action,
    Nothing,
    LockScreenStore.Intent,
    >

private typealias UnlockActionHandler = ActionHandler<
    LockScreenStore.State,
    LockScreenStore.Message,
    LockScreenStore.Action,
    Nothing,
    LockScreenStore.Action,
    >

@BindingContainer
internal interface LockUnlockBindings {

    @Binds
    val DefaultLockScreenComponent.Factory.bind: LockScreenComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Intent.OnStart::class)
    val OnStartHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Intent.OnUnlockClick::class)
    val OnUnlockClickHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Intent.OnPromptResult::class)
    val OnPromptResultHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Intent.OnOpenSettingsClick::class)
    val OnOpenSettingsClickHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Action.ObserveAppLock::class)
    val ObserveAppLockHandler.bind: UnlockActionHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Action.CheckScreenLock::class)
    val CheckScreenLockHandler.bind: UnlockActionHandler
}
