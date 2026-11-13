package by.overpas.notes.nav

import by.overpas.notes.DefaultRootComponent.SheetConfig
import by.overpas.notes.di.RootScope
import by.overpas.notes.feature.add.note.AddNoteNavigator
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.dismiss
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootAddNoteNavigator(private val slotNavigation: SlotNavigation<SheetConfig>) :
    AddNoteNavigator {

    override fun close() {
        slotNavigation.dismiss()
    }
}
