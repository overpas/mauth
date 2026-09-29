package by.overpas.notes

import by.overpas.notes.feature.add.note.AddNoteNavigator
import by.overpas.notes.feature.note.list.NoteListNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNull

internal class RootAddNoteNavigatorTest {

    private val testRootNavigationGraph = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var noteListNavigator: NoteListNavigator

    @Inject
    private lateinit var sut: AddNoteNavigator

    @BeforeTest
    fun setup() {
        testRootNavigationGraph.inject(this)
    }

    @Test
    fun `close hides the AddNote sheet`() {
        noteListNavigator.navigateToAddNote()

        sut.close()
        val actual = rootNavigator.sheet.value.child

        assertNull(actual)
    }
}
