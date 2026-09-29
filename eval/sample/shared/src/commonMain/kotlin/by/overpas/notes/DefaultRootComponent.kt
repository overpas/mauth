package by.overpas.notes

import by.overpas.notes.di.RootScope
import by.overpas.notes.feature.add.note.AddNoteComponent
import by.overpas.notes.feature.note.detail.NoteDetailComponent
import by.overpas.notes.feature.note.list.NoteListComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.serialization.Serializable

interface RootComponent {

    val stack: Value<ChildStack<*, Child>>

    val sheet: Value<ChildSlot<*, SheetChild>>

    sealed interface Child {

        class NoteList(val component: NoteListComponent) : Child

        class NoteDetail(val component: NoteDetailComponent) : Child
    }

    sealed interface SheetChild {

        class AddNote(val component: AddNoteComponent) : SheetChild
    }
}

@Inject
@ContributesBinding(RootScope::class, binding<RootComponent>())
internal class DefaultRootComponent(
    context: ComponentContext,
    rootNavigator: RootNavigator,
) : RootComponent,
    ComponentContext by context {

    override val stack: Value<ChildStack<*, RootComponent.Child>> =
        rootNavigator.stack

    override val sheet: Value<ChildSlot<*, RootComponent.SheetChild>> =
        rootNavigator.sheet

    @Serializable
    internal sealed interface Config {

        @Serializable
        data object NoteList : Config

        @Serializable
        data class NoteDetail(val noteId: Long) : Config
    }

    @Serializable
    internal sealed interface SheetConfig {

        @Serializable
        data object AddNote : SheetConfig
    }
}
