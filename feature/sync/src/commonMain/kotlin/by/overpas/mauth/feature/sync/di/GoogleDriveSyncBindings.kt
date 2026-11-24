package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.sync.DefaultGoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.GoogleDriveSyncComponent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.handlers.CompleteSignInHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnBackClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnConsentResultHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnDeleteBackupClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnDeleteConfirmClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnDismissHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnKeepBackupClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnResumeHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnSignInAgainClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.OnSwitchClickHandler
import by.overpas.mauth.feature.sync.toggle.handlers.StartSignInHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias ToggleIntentHandler = IntentHandler<State, Message, Action, Label, Intent>

private typealias ToggleActionHandler = ActionHandler<State, Message, Action, Label, Action>

@BindingContainer
internal interface GoogleDriveSyncBindings {

    @Binds
    val DefaultGoogleDriveSyncComponent.Factory.bind: GoogleDriveSyncComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSwitchClick::class)
    val OnSwitchClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSignInAgainClick::class)
    val OnSignInAgainClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnConsentResult::class)
    val OnConsentResultHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnKeepBackupClick::class)
    val OnKeepBackupClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteBackupClick::class)
    val OnDeleteBackupClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDeleteConfirmClick::class)
    val OnDeleteConfirmClickHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDismiss::class)
    val OnDismissHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnResume::class)
    val OnResumeHandler.bind: ToggleIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Action.StartSignIn::class)
    val StartSignInHandler.bind: ToggleActionHandler

    @Binds
    @IntoMap
    @ClassKey(Action.CompleteSignIn::class)
    val CompleteSignInHandler.bind: ToggleActionHandler
}
