package by.overpas.notes.feature.note.list

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.instanceScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface NoteListComponent {

    val state: StateFlow<NoteListState>

    fun onNoteClick(noteId: Long)

    fun onAddClick()

    fun interface Factory {

        fun create(componentContext: ComponentContext): NoteListComponent
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
internal class DefaultNoteListComponent(
    @Assisted componentContext: ComponentContext,
    noteListStoreFactory: NoteListStoreFactory,
    private val navigator: NoteListNavigator,
) : NoteListComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        noteListStoreFactory.create()
    }

    override val state: StateFlow<NoteListState> = store.stateFlow
        .map { state -> NoteListState(notes = state.notes) }
        .stateIn(scope = instanceScope, started = componentSharing, initialValue = NoteListState())

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: NoteListStore.Label) {
        when (label) {
            is NoteListStore.Label.OpenNote -> {
                navigator.navigateToNoteDetail(label.noteId)
            }

            NoteListStore.Label.OpenAddNote -> {
                navigator.navigateToAddNote()
            }
        }
    }

    override fun onNoteClick(noteId: Long) {
        store.accept(NoteListStore.Intent.OnNoteClick(noteId))
    }

    override fun onAddClick() {
        store.accept(NoteListStore.Intent.OnAddClick)
    }

    @AssistedFactory
    internal abstract class Factory : NoteListComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultNoteListComponent
    }
}

class PreviewNoteListComponent : NoteListComponent {

    override val state: StateFlow<NoteListState> = MutableStateFlow(
        NoteListState(
            listOf(
                NoteItem(id = 2L, content = "Call mum"),
                NoteItem(id = 1L, content = "Buy milk"),
            ),
        ),
    )

    override fun onNoteClick(noteId: Long) =
        Unit

    override fun onAddClick() =
        Unit
}
