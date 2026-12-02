package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.accounts.AccountsAddComponent
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsImageComponent
import by.overpas.mauth.feature.accounts.DefaultAccountsAddComponent
import by.overpas.mauth.feature.accounts.DefaultAccountsComponent
import by.overpas.mauth.feature.accounts.DefaultAccountsImageComponent
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.handlers.OnAddButtonClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnAddMenuDismissHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnChooseImageClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnEnterManuallyClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnImportClickHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnReadingChangeHandler
import by.overpas.mauth.feature.accounts.add.handlers.OnScanClickHandler
import by.overpas.mauth.feature.accounts.image.AccountImageStore
import by.overpas.mauth.feature.accounts.image.handlers.FindAccountHandler
import by.overpas.mauth.feature.accounts.image.handlers.OnChooseAnotherClickHandler
import by.overpas.mauth.feature.accounts.image.handlers.OnImagePickedHandler
import by.overpas.mauth.feature.accounts.image.handlers.OnImageRequestHandler
import by.overpas.mauth.feature.accounts.image.handlers.OnPickerLaunchHandler
import by.overpas.mauth.feature.accounts.image.handlers.OnProblemDismissHandler
import by.overpas.mauth.feature.accounts.image.handlers.ReadImageHandler
import by.overpas.mauth.feature.accounts.image.handlers.SaveAccountHandler
import by.overpas.mauth.feature.accounts.image.handlers.ShowReadingHandler
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.list.handlers.LoadAccountsHandler
import by.overpas.mauth.feature.accounts.list.handlers.OnAccountClickHandler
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
import by.overpas.mauth.feature.accounts.more.MoreMenuStore
import by.overpas.mauth.feature.accounts.more.handlers.OnAppLockSettingsClickHandler
import by.overpas.mauth.feature.accounts.more.handlers.OnExportClickHandler
import by.overpas.mauth.feature.accounts.more.handlers.OnMoreClickHandler
import by.overpas.mauth.feature.accounts.more.handlers.OnMoreDismissHandler
import by.overpas.mauth.feature.accounts.more.handlers.OnSyncClickHandler
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.handlers.ExpireNotificationHandler
import by.overpas.mauth.feature.accounts.notification.handlers.ObserveAccountResultsHandler
import by.overpas.mauth.feature.accounts.notification.handlers.PostNotificationHandler
import by.overpas.mauth.feature.accounts.notification.handlers.ShowNotificationHandler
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

private typealias ImageIntentHandler = IntentHandler<
    AccountImageStore.State,
    AccountImageStore.Message,
    AccountImageStore.Action,
    AccountImageStore.Label,
    AccountImageStore.Intent,
    >

private typealias ImageActionHandler = ActionHandler<
    AccountImageStore.State,
    AccountImageStore.Message,
    AccountImageStore.Action,
    AccountImageStore.Label,
    AccountImageStore.Action,
    >

private typealias AddIntentHandler = IntentHandler<
    AccountAddStore.State,
    AccountAddStore.Message,
    Nothing,
    AccountAddStore.Label,
    AccountAddStore.Intent,
    >

private typealias MoreIntentHandler = IntentHandler<
    MoreMenuStore.State,
    MoreMenuStore.Message,
    Nothing,
    MoreMenuStore.Label,
    MoreMenuStore.Intent,
    >

@BindingContainer
internal interface AccountsBindings {

    @Binds
    val DefaultAccountsComponent.Factory.bind: AccountsComponent.Factory

    @Binds
    val DefaultAccountsAddComponent.Factory.bind: AccountsAddComponent.Factory

    @Binds
    val DefaultAccountsImageComponent.Factory.bind: AccountsImageComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(AccountListStore.Intent.OnAccountClick::class)
    val OnAccountClickHandler.bind: ListIntentHandler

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
    @ClassKey(MoreMenuStore.Intent.OnMoreClick::class)
    val OnMoreClickHandler.bind: MoreIntentHandler

    @Binds
    @IntoMap
    @ClassKey(MoreMenuStore.Intent.OnMoreDismiss::class)
    val OnMoreDismissHandler.bind: MoreIntentHandler

    @Binds
    @IntoMap
    @ClassKey(MoreMenuStore.Intent.OnExportClick::class)
    val OnExportClickHandler.bind: MoreIntentHandler

    @Binds
    @IntoMap
    @ClassKey(MoreMenuStore.Intent.OnSyncClick::class)
    val OnSyncClickHandler.bind: MoreIntentHandler

    @Binds
    @IntoMap
    @ClassKey(MoreMenuStore.Intent.OnAppLockSettingsClick::class)
    val OnAppLockSettingsClickHandler.bind: MoreIntentHandler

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
    @ClassKey(AccountNotificationStore.Action.Show::class)
    val ShowNotificationHandler.bind: NotificationActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountNotificationStore.Action.ObserveResults::class)
    val ObserveAccountResultsHandler.bind: NotificationActionHandler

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
    @ClassKey(AccountAddStore.Intent.OnReadingChange::class)
    val OnReadingChangeHandler.bind: AddIntentHandler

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
    @ClassKey(AccountAddStore.Intent.OnImportClick::class)
    val OnImportClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountAddStore.Intent.OnChooseImageClick::class)
    val OnChooseImageClickHandler.bind: AddIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Intent.OnImageRequest::class)
    val OnImageRequestHandler.bind: ImageIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Intent.OnPickerLaunch::class)
    val OnPickerLaunchHandler.bind: ImageIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Intent.OnImagePicked::class)
    val OnImagePickedHandler.bind: ImageIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Intent.OnProblemDismiss::class)
    val OnProblemDismissHandler.bind: ImageIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Intent.OnChooseAnotherClick::class)
    val OnChooseAnotherClickHandler.bind: ImageIntentHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Action.Read::class)
    val ReadImageHandler.bind: ImageActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Action.FindAccount::class)
    val FindAccountHandler.bind: ImageActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Action.Save::class)
    val SaveAccountHandler.bind: ImageActionHandler

    @Binds
    @IntoMap
    @ClassKey(AccountImageStore.Action.ShowReading::class)
    val ShowReadingHandler.bind: ImageActionHandler
}
