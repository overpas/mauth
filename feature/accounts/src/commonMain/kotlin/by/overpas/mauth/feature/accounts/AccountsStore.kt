package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object AccountsStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.AccountsUpdated -> {
                copy(items = message.items, isLoaded = true)
            }

            is Message.MenuOpened -> {
                copy(menuAccountId = message.accountId)
            }

            Message.MenuClosed -> {
                copy(menuAccountId = null)
            }

            is Message.ConfirmationOpened -> {
                copy(menuAccountId = null, confirmationAccountId = message.accountId)
            }

            Message.ConfirmationClosed -> {
                copy(confirmationAccountId = null)
            }

            is Message.ToastShown -> {
                copy(toast = message.toast, lastToastId = message.toast.id)
            }

            is Message.ToastHidden -> {
                if (toast?.id == message.toastId) copy(toast = null) else this
            }
        }
    }

    internal sealed interface Intent {

        data class OnAccountClick(val accountId: String) : Intent

        data class OnAccountLongClick(val accountId: String) : Intent

        data object OnMenuDismiss : Intent

        data object OnNextCodeClick : Intent

        data object OnEditClick : Intent

        data object OnRemoveClick : Intent

        data object OnRemoveConfirm : Intent

        data object OnRemoveCancel : Intent

        data object OnAddClick : Intent
    }

    internal sealed interface Action {

        data object Load : Action

        data class HideToast(val toastId: Long) : Action
    }

    internal sealed interface Message {

        data class AccountsUpdated(val items: List<AccountItem>) : Message

        data class MenuOpened(val accountId: String) : Message

        data object MenuClosed : Message

        data class ConfirmationOpened(val accountId: String) : Message

        data object ConfirmationClosed : Message

        data class ToastShown(val toast: Toast) : Message

        data class ToastHidden(val toastId: Long) : Message
    }

    internal sealed interface Label {

        data object NavigateToAddManually : Label
    }

    internal data class Toast(
        val id: Long,
        val message: AccountsToast,
    )

    internal data class State(
        val items: List<AccountItem> = emptyList(),
        val isLoaded: Boolean = false,
        val menuAccountId: String? = null,
        val confirmationAccountId: String? = null,
        val toast: Toast? = null,
        val lastToastId: Long = 0L,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: AccountsExecutorFactory,
    ) : AccountsStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountsStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Load)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
