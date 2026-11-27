package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.DefaultAppLockSettingsComponent
import by.overpas.mauth.feature.lock.DefaultLockScreenComponent
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore
import by.overpas.mauth.feature.lock.settings.handlers.OnBackClickHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnResumeHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnSwitchClickHandler
import by.overpas.mauth.feature.lock.unlock.LockScreenStore
import by.overpas.mauth.feature.lock.unlock.handlers.CheckScreenLockHandler
import by.overpas.mauth.feature.lock.unlock.handlers.ObserveAppLockHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnStartHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnUnlockClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import by.overpas.mauth.feature.lock.settings.handlers.OnOpenSettingsClickHandler as SettingsOnOpenSettingsClickHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnPromptResultHandler as SettingsOnPromptResultHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnOpenSettingsClickHandler as UnlockOnOpenSettingsClickHandler
import by.overpas.mauth.feature.lock.unlock.handlers.OnPromptResultHandler as UnlockOnPromptResultHandler

private typealias SettingsIntentHandler = IntentHandler<
    AppLockSettingsStore.State,
    AppLockSettingsStore.Message,
    Nothing,
    AppLockSettingsStore.Label,
    AppLockSettingsStore.Intent,
    >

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
internal interface LockBindings {

    @Binds
    val DefaultAppLockSettingsComponent.Factory.bind: AppLockSettingsComponent.Factory

    @Binds
    val DefaultLockScreenComponent.Factory.bind: LockScreenComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnResume::class)
    val OnResumeHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnSwitchClick::class)
    val OnSwitchClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnPromptResult::class)
    val SettingsOnPromptResultHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnOpenSettingsClick::class)
    val SettingsOnOpenSettingsClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnBackClick::class)
    val OnBackClickHandler.bind: SettingsIntentHandler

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
    val UnlockOnPromptResultHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Intent.OnOpenSettingsClick::class)
    val UnlockOnOpenSettingsClickHandler.bind: UnlockIntentHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Action.ObserveAppLock::class)
    val ObserveAppLockHandler.bind: UnlockActionHandler

    @Binds
    @IntoMap
    @ClassKey(LockScreenStore.Action.CheckScreenLock::class)
    val CheckScreenLockHandler.bind: UnlockActionHandler
}
