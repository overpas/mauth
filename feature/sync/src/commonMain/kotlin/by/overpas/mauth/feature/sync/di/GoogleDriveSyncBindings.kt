package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.sync.DefaultGoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import by.overpas.mauth.feature.sync.settings.handlers.CompleteSignInHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnBackClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnConsentResultHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnConsentShownHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnDeleteBackupClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnDeleteConfirmClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnDismissHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnKeepBackupClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnResumeHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnSignInAgainClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnSwitchClickHandler
import by.overpas.mauth.feature.sync.settings.handlers.OnTurnOnConfirmedHandler
import by.overpas.mauth.feature.sync.settings.handlers.StartSignInHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias SettingsIntentHandler = IntentHandler<State, Message, Action, Label, Intent>

private typealias SettingsActionHandler = ActionHandler<State, Message, Action, Label, Action>

@BindingContainer
internal interface GoogleDriveSyncBindings {

    @Binds
    val DefaultGoogleDriveSyncComponent.Factory.bind: GoogleDriveSyncComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSwitchClick::class)
    val OnSwitchClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTurnOnConfirmed::class)
    val OnTurnOnConfirmedHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSignInAgainClick::class)
    val OnSignInAgainClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnConsentShown::class)
    val OnConsentShownHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnConsentResult::class)
    val OnConsentResultHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnKeepBackupClick::class)
    val OnKeepBackupClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteBackupClick::class)
    val OnDeleteBackupClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteConfirmClick::class)
    val OnDeleteConfirmClickHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDismiss::class)
    val OnDismissHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnResume::class)
    val OnResumeHandler.bind: SettingsIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Action.StartSignIn::class)
    val StartSignInHandler.bind: SettingsActionHandler

    @Binds
    @IntoMap
    @ClassKey(Action.CompleteSignIn::class)
    val CompleteSignInHandler.bind: SettingsActionHandler
}
