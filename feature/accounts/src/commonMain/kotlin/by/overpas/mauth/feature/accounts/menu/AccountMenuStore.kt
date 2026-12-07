package by.overpas.mauth.feature.accounts.menu

import by.overpas.mauth.feature.accounts.di.AccountsScope
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AccountMenuStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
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
        }
    }

    internal sealed interface Intent {

        data class OnAccountLongClick(val accountId: String) : Intent

        data object OnMenuDismiss : Intent

        data object OnNextCodeClick : Intent

        data object OnEditClick : Intent

        data object OnRemoveClick : Intent

        data object OnRemoveConfirm : Intent

        data object OnRemoveCancel : Intent
    }

    internal sealed interface Message {

        data class MenuOpened(val accountId: String) : Message

        data object MenuClosed : Message

        data class ConfirmationOpened(val accountId: String) : Message

        data object ConfirmationClosed : Message
    }

    internal sealed interface Label {

        data class Notify(val notification: AccountsNotification) : Label

        data class NavigateToEdit(val accountId: String) : Label
    }

    internal data class State(
        val menuAccountId: String? = null,
        val confirmationAccountId: String? = null,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountMenuExecutorFactory,
    ) : AccountMenuStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountMenuStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
