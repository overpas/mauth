package by.overpas.notes.feature.note.detail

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

interface NoteDetailComponent {

    val state: StateFlow<NoteDetailState>

    fun onContentChange(content: String)

    fun onBackClick()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            noteId: Long,
        ): NoteDetailComponent
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
internal class DefaultNoteDetailComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted noteId: Long,
    noteDetailStoreFactory: NoteDetailStoreFactory,
    private val navigator: NoteDetailNavigator,
) : NoteDetailComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        noteDetailStoreFactory.create(noteId)
    }

    override val state: StateFlow<NoteDetailState> = store.stateFlow
        .map { state -> NoteDetailState(content = state.content) }
        .stateIn(
            scope = instanceScope,
            started = componentSharing,
            initialValue = NoteDetailState(),
        )

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: NoteDetailStore.Label) {
        when (label) {
            NoteDetailStore.Label.NavigateBack -> {
                navigator.navigateBack()
            }
        }
    }

    override fun onContentChange(content: String) {
        store.accept(NoteDetailStore.Intent.OnContentChange(content))
    }

    override fun onBackClick() {
        store.accept(NoteDetailStore.Intent.OnBackClick)
    }

    @AssistedFactory
    internal abstract class Factory : NoteDetailComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            noteId: Long,
        ): DefaultNoteDetailComponent
    }
}

class PreviewNoteDetailComponent : NoteDetailComponent {

    override val state: StateFlow<NoteDetailState> = MutableStateFlow(
        NoteDetailState(content = "Buy milk"),
    )

    override fun onContentChange(content: String) =
        Unit

    override fun onBackClick() =
        Unit
}
