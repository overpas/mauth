package by.overpas.notes.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.notes.RootComponent
import by.overpas.notes.feature.add.note.ui.AddNoteUi
import by.overpas.notes.feature.note.detail.ui.NoteDetailUi
import by.overpas.notes.feature.note.list.ui.NoteListUi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@Composable
fun RootUi(
    component: RootComponent,
    modifier: Modifier = Modifier,
) {
    val sheet by component.sheet.subscribeAsState()
    Box(modifier = modifier) {
        Children(
            stack = component.stack,
            modifier = Modifier
                .fillMaxSize()
                .testTag(RootTags.CHILDREN),
        ) { createdChild ->
            when (val child = createdChild.instance) {
                is RootComponent.Child.NoteList -> {
                    NoteListUi(
                        component = child.component,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is RootComponent.Child.NoteDetail -> {
                    NoteDetailUi(
                        component = child.component,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        sheet.child?.let { child ->
            when (val sheetChild = child.instance) {
                is RootComponent.SheetChild.AddNote -> {
                    AddNoteUi(component = sheetChild.component)
                }
            }
        }
    }
}
