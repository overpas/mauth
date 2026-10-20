package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsEntryComponent
import by.overpas.mauth.feature.accounts.DefaultAccountsComponent
import by.overpas.mauth.feature.accounts.DefaultAccountsEntryComponent
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.handlers.OnAddButtonClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnAddMenuDismissHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnCameraAccessResultHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnCameraSheetDismissHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnEnterManuallyClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnOpenSettingsClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnScanClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnUseCameraClickHandler
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.list.handlers.LoadAccountsHandler
import by.overpas.mauth.feature.accounts.list.handlers.OnAccountClickHandler
import by.overpas.mauth.feature.accounts.list.handlers.OnAddClickHandler
import by.overpas.mauth.feature.accounts.list.handlers.OnSearchClearHandler
import by.overpas.mauth.feature.accounts.list.handlers.OnSearchQueryChangeHandler
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.menu.handlers.OnAccountLongClickHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnEditClickHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnMenuDismissHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnNextCodeClickHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnRemoveCancelHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnRemoveClickHandler
import by.overpas.mauth.feature.accounts.menu.handlers.OnRemoveConfirmHandler
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.handlers.ExpireNotificationHandler
import by.overpas.mauth.feature.accounts.notification.handlers.PostNotificationHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias ListIntentHandler = IntentHandler<
    AccountListStore.State,
    AccountListStore.Message,
    AccountListStore.Action,
    AccountListStore.Label,
    AccountListStore.Intent,
    >

private typealias ListActionHandler = ActionHandler<
    AccountListStore.State,
    AccountListStore.Message,
    AccountListStore.Action,
    AccountListStore.Label,
    AccountListStore.Action,
    >

private typealias MenuIntentHandler = IntentHandler<
    AccountMenuStore.State,
    AccountMenuStore.Message,
    Nothing,
    AccountMenuStore.Label,
    AccountMenuStore.Intent,
    >

private typealias NotificationIntentHandler = IntentHandler<
    AccountNotificationStore.State,
    AccountNotificationStore.Message,
    AccountNotificationStore.Action,
    Nothing,
    AccountNotificationStore.Intent,
    >

private typealias NotificationActionHandler = ActionHandler<
    AccountNotificationStore.State,
    AccountNotificationStore.Message,
    AccountNotificationStore.Action,
    Nothing,
    AccountNotificationStore.Action,
    >

private typealias AddIntentHandler = IntentHandler<
    AccountAddStore.State,
    AccountAddStore.Message,
    Nothing,
    AccountAddStore.Label,
    AccountAddStore.Intent,
    >

@BindingContainer
internal interface AccountsBindings {

    @Binds
    val DefaultAccountsComponent.Factory.bind: AccountsComponent.Factory

    @Binds
    val DefaultAccountsEntryComponent.Factory.bind: AccountsEntryComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Intent.OnAccountClick::class)
    val OnAccountClickHandler.bind: ListIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Intent.OnAddClick::class)
    val OnAddClickHandler.bind: ListIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Intent.OnSearchQueryChange::class)
    val OnSearchQueryChangeHandler.bind: ListIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Intent.OnSearchClear::class)
    val OnSearchClearHandler.bind: ListIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Action.Load::class)
    val LoadAccountsHandler.bind: ListActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnAccountLongClick::class)
    val OnAccountLongClickHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnMenuDismiss::class)
    val OnMenuDismissHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnNextCodeClick::class)
    val OnNextCodeClickHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnEditClick::class)
    val OnEditClickHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnRemoveClick::class)
    val OnRemoveClickHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnRemoveConfirm::class)
    val OnRemoveConfirmHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountMenuStore.Intent.OnRemoveCancel::class)
    val OnRemoveCancelHandler.bind: MenuIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountNotificationStore.Intent.Post::class)
    val PostNotificationHandler.bind: NotificationIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountNotificationStore.Action.Expire::class)
    val ExpireNotificationHandler.bind: NotificationActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnAddButtonClick::class)
    val OnAddButtonClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnAddMenuDismiss::class)
    val OnAddMenuDismissHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnScanClick::class)
    val OnScanClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnEnterManuallyClick::class)
    val OnEnterManuallyClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnCameraSheetDismiss::class)
    val OnCameraSheetDismissHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnUseCameraClick::class)
    val OnUseCameraClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnCameraAccessResult::class)
    val OnCameraAccessResultHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnOpenSettingsClick::class)
    val OnOpenSettingsClickHandler.bind: AddIntentHandler
}
