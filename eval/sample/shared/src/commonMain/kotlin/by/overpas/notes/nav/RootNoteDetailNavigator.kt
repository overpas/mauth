package by.overpas.notes.nav

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.di.RootScope
import by.overpas.notes.feature.note.detail.NoteDetailNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootNoteDetailNavigator(private val stackNavigation: StackNavigation<Config>) :
    NoteDetailNavigator {

    override fun navigateBack() {
        stackNavigation.pop()
    }
}
