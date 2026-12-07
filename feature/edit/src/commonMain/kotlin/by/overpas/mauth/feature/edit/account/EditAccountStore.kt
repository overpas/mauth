package by.overpas.mauth.feature.edit.account

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.edit.di.EditAccountScope
import by.overpas.mauth.feature.edit.di.EditedAccountId
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object EditAccountStore {

    internal val reducer = Reducer<State, Message> { msg ->
        when (msg) {
            is Message.Loaded -> copy(
                name = if (isInputRestored) name else msg.name,
                issuer = if (isInputRestored) issuer else msg.issuer,
                note = if (isInputRestored) note else msg.note,
                stored = EditAccountFields(name = msg.name, issuer = msg.issuer, note = msg.note),
            )

            is Message.NameChanged -> copy(name = msg.name)

            is Message.NameErrorChanged -> copy(isNameErrorShown = msg.isShown)

            is Message.IssuerChanged -> copy(issuer = msg.issuer)

            is Message.NoteChanged -> copy(note = msg.note)

            is Message.SaveFailed -> copy(failedSaveCount = failedSaveCount + 1)

            is Message.InputChecked -> copy(isSaveEnabled = msg.isSaveEnabled)
        }
    }

    sealed interface Intent {

        data class OnNameChange(val name: String) : Intent

        data class OnIssuerChange(val issuer: String) : Intent

        data class OnNoteChange(val note: String) : Intent

        data object OnSaveClick : Intent

        data object OnBackClick : Intent
    }

    internal sealed interface Action {

        data object Load : Action

        data object CheckInput : Action
    }

    sealed interface Label {

        data class Saved(val accountId: String) : Label

        data object NavigateBack : Label
    }

    internal sealed interface Message {

        data class Loaded(
            val name: String,
            val issuer: String,
            val note: String,
        ) : Message

        data class NameChanged(val name: String) : Message

        data class NameErrorChanged(val isShown: Boolean) : Message

        data class IssuerChanged(val issuer: String) : Message

        data class NoteChanged(val note: String) : Message

        data object SaveFailed : Message

        data class InputChecked(val isSaveEnabled: Boolean) : Message
    }

    data class EditAccountFields(
        val name: String,
        val issuer: String,
        val note: String,
    )

    data class State(
        val accountId: String,
        val name: String = "",
        val issuer: String = "",
        val note: String = "",
        val stored: EditAccountFields? = null,
        val isInputRestored: Boolean = false,
        val isNameErrorShown: Boolean = false,
        val failedSaveCount: Int = 0,
        val isSaveEnabled: Boolean = false,
    )

    @Inject
    @ContributesBinding(EditAccountScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        @EditedAccountId
        private val accountId: String,
        private val executorFactory: EditAccountExecutorFactory,
    ) : EditAccountStoreFactory {

        override fun create(savedInput: EditAccountSavedInput?): Store<Intent, State, Label> =
            storeFactory.create(
                name = "EditAccountStore",
                initialState = savedInput.toState(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Load)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )

        private fun EditAccountSavedInput?.toState(): State =
            if (this == null) {
                State(accountId = accountId)
            } else {
                State(
                    accountId = accountId,
                    name = name,
                    issuer = issuer,
                    note = note,
                    isInputRestored = true,
                    isNameErrorShown = name.isBlank(),
                )
            }
    }
}
