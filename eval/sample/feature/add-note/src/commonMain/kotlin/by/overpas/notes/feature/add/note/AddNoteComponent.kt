package by.overpas.notes.feature.add.note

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

interface AddNoteComponent {

    val state: StateFlow<AddNoteState>

    fun onContentChange(content: String)

    fun onSaveClick()

    fun onDismiss()

    fun interface Factory {

        fun create(componentContext: ComponentContext): AddNoteComponent
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@AssistedInject
internal class DefaultAddNoteComponent(
    @Assisted componentContext: ComponentContext,
    addNoteStoreFactory: AddNoteStoreFactory,
    private val navigator: AddNoteNavigator,
) : AddNoteComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        addNoteStoreFactory.create()
    }

    override val state: StateFlow<AddNoteState> = store.stateFlow
        .map { state -> AddNoteState(content = state.content, isSaveEnabled = state.isSaveEnabled) }
        .stateIn(scope = instanceScope, started = componentSharing, initialValue = AddNoteState())

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AddNoteStore.Label) {
        when (label) {
            AddNoteStore.Label.Saved,
            AddNoteStore.Label.Dismissed,
            -> {
                navigator.close()
            }
        }
    }

    override fun onContentChange(content: String) {
        store.accept(AddNoteStore.Intent.OnContentChange(content))
    }

    override fun onSaveClick() {
        store.accept(AddNoteStore.Intent.OnSaveClick)
    }

    override fun onDismiss() {
        store.accept(AddNoteStore.Intent.OnDismiss)
    }

    @AssistedFactory
    internal abstract class Factory : AddNoteComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAddNoteComponent
    }
}

class PreviewAddNoteComponent : AddNoteComponent {

    override val state: StateFlow<AddNoteState> = MutableStateFlow(
        AddNoteState(content = "Buy milk", isSaveEnabled = true),
    )

    override fun onContentChange(content: String) =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onDismiss() =
        Unit
}
