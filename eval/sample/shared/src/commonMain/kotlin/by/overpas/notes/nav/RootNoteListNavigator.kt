package by.overpas.notes.nav

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.DefaultRootComponent.SheetConfig
import by.overpas.notes.di.RootScope
import by.overpas.notes.feature.note.list.NoteListNavigator
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pushNew
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootNoteListNavigator(
    private val stackNavigation: StackNavigation<Config>,
    private val slotNavigation: SlotNavigation<SheetConfig>,
) : NoteListNavigator {

    override fun navigateToNoteDetail(noteId: Long) {
        stackNavigation.pushNew(Config.NoteDetail(noteId))
    }

    override fun navigateToAddNote() {
        slotNavigation.activate(SheetConfig.AddNote)
    }
}
