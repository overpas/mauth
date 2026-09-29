package by.overpas.notes.feature.add.note

import by.overpas.notes.feature.add.note.di.AddNoteScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AddNoteStore {

    internal val reducer = Reducer<State, Message> { message ->
        when (message) {
            is Message.ContentChanged -> copy(content = message.content)
        }
    }

    sealed interface Intent {

        data class OnContentChange(val content: String) : Intent

        data object OnSaveClick : Intent

        data object OnDismiss : Intent
    }

    sealed interface Message {

        data class ContentChanged(val content: String) : Message
    }

    sealed interface Label {

        data object Saved : Label

        data object Dismissed : Label
    }

    data class State(val content: String = "") {

        val isSaveEnabled: Boolean
            get() = content.isNotBlank()
    }

    @Inject
    @ContributesBinding(AddNoteScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AddNoteExecutorFactory,
    ) : AddNoteStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = "AddNoteStore",
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
