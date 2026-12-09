package by.overpas.mauth.feature.export.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.export.DefaultExportComponent
import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.handlers.LoadAccountsHandler
import by.overpas.mauth.feature.export.session.handlers.OnBackClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnCancelWarningClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnCloseClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnConfirmWarningClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnDoneClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnNextClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnPreviousClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnShowCodesClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnSingleCodesClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnTickAllClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnTickClickHandler
import by.overpas.mauth.feature.export.session.handlers.OnTransferCodesClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias SessionIntentHandler = IntentHandler<State, Message, Action, Label, Intent>

private typealias SessionActionHandler = ActionHandler<State, Message, Action, Label, Action>

@BindingContainer
internal interface ExportBindings {

    @Binds
    val DefaultExportComponent.Factory.bind: ExportComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTransferCodesClick::class)
    val OnTransferCodesClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSingleCodesClick::class)
    val OnSingleCodesClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTickClick::class)
    val OnTickClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTickAllClick::class)
    val OnTickAllClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnShowCodesClick::class)
    val OnShowCodesClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnConfirmWarningClick::class)
    val OnConfirmWarningClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCancelWarningClick::class)
    val OnCancelWarningClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnPreviousClick::class)
    val OnPreviousClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNextClick::class)
    val OnNextClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCloseClick::class)
    val OnCloseClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDoneClick::class)
    val OnDoneClickHandler.bind: SessionIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Action.Load::class)
    val LoadAccountsHandler.bind: SessionActionHandler
}
