package by.overpas.notes.feature.note.detail

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.notes.feature.note.detail.di.NoteDetailScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object NoteDetailStore {

    internal val reducer = Reducer<State, Message> { message ->
        when (message) {
            is Message.ContentLoaded -> copy(content = message.content)
            is Message.ContentChanged -> copy(content = message.content)
        }
    }

    sealed interface Intent {

        data class OnContentChange(val content: String) : Intent

        data object OnBackClick : Intent
    }

    sealed interface Action {

        data object LoadNote : Action
    }

    sealed interface Message {

        data class ContentLoaded(val content: String) : Message

        data class ContentChanged(val content: String) : Message
    }

    sealed interface Label {

        data object NavigateBack : Label
    }

    data class State(
        val noteId: Long,
        val content: String = "",
    )

    @Inject
    @ContributesBinding(NoteDetailScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: NoteDetailExecutorFactory,
    ) : NoteDetailStoreFactory {

        override fun create(noteId: Long): Store<Intent, State, Label> =
            storeFactory.create(
                name = "NoteDetailStore",
                initialState = State(noteId = noteId),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.LoadNote)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
