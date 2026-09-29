package by.overpas.notes

import by.overpas.notes.feature.note.detail.NoteDetailNavigator
import by.overpas.notes.feature.note.list.NoteListNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootNoteDetailNavigatorTest {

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
    private lateinit var sut: NoteDetailNavigator

    @BeforeTest
    fun setup() {
        testRootNavigationGraph.inject(this)
    }

    @Test
    fun `navigateBack returns to NoteList`() {
        noteListNavigator.navigateToNoteDetail(1L)

        sut.navigateBack()
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteList>(actual)
    }
}
