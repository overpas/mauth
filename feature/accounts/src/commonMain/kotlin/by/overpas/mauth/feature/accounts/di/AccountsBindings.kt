package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.DefaultAccountsComponent
import by.overpas.mauth.feature.accounts.handlers.HideToastHandler
import by.overpas.mauth.feature.accounts.handlers.LoadAccountsHandler
import by.overpas.mauth.feature.accounts.handlers.OnAccountClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnAccountLongClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnAddClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnEditClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnMenuDismissHandler
import by.overpas.mauth.feature.accounts.handlers.OnNextCodeClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnRemoveCancelHandler
import by.overpas.mauth.feature.accounts.handlers.OnRemoveClickHandler
import by.overpas.mauth.feature.accounts.handlers.OnRemoveConfirmHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface AccountsBindings {

    @Binds
    val DefaultAccountsComponent.Factory.bind: AccountsComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAccountClick::class)
    val OnAccountClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAccountLongClick::class)
    val OnAccountLongClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnMenuDismiss::class)
    val OnMenuDismissHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNextCodeClick::class)
    val OnNextCodeClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnEditClick::class)
    val OnEditClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnRemoveClick::class)
    val OnRemoveClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnRemoveConfirm::class)
    val OnRemoveConfirmHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnRemoveCancel::class)
    val OnRemoveCancelHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAddClick::class)
    val OnAddClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Action.Load::class)
    val LoadAccountsHandler.bind: ActionHandler<State, Message, Action, Label, Action>

    @Binds
    @IntoMap
    @ClassKey(Action.HideToast::class)
    val HideToastHandler.bind: ActionHandler<State, Message, Action, Label, Action>
}
