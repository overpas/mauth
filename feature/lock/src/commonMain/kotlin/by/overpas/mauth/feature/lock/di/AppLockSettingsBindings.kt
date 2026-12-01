package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.lock.AppLockSettingsComponent
import by.overpas.mauth.feature.lock.DefaultAppLockSettingsComponent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore
import by.overpas.mauth.feature.lock.settings.handlers.OnBackClickHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnOpenSettingsClickHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnPromptResultHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnResumeHandler
import by.overpas.mauth.feature.lock.settings.handlers.OnSwitchClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias SettingsIntentHandler = IntentHandler<
    AppLockSettingsStore.State,
    AppLockSettingsStore.Message,
    Nothing,
    AppLockSettingsStore.Label,
    AppLockSettingsStore.Intent,
    >

@BindingContainer
internal interface AppLockSettingsBindings {

    @Binds
    val DefaultAppLockSettingsComponent.Factory.bind: AppLockSettingsComponent.Factory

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
    val OnPromptResultHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnOpenSettingsClick::class)
    val OnOpenSettingsClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AppLockSettingsStore.Intent.OnBackClick::class)
    val OnBackClickHandler.bind: SettingsIntentHandler
}
