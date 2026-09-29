package by.overpas.notes

import by.overpas.notes.feature.note.list.NoteListNavigator
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootNoteListNavigatorTest {

    private val testRootNavigationGraph = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootDependencies = FakeRootDependencies(),
        )

    @Inject
    private lateinit var rootNavigator: RootNavigator

    @Inject
    private lateinit var sut: NoteListNavigator

    @BeforeTest
    fun setup() {
        testRootNavigationGraph.inject(this)
    }

    @Test
    fun `navigateToNoteDetail makes NoteDetail the active child`() {
        sut.navigateToNoteDetail(1L)
        val actual = rootNavigator.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteDetail>(actual)
    }

    @Test
    fun `navigateToAddNote shows the AddNote sheet`() {
        sut.navigateToAddNote()
        val actual = rootNavigator.sheet.value.child?.instance

        assertIs<RootComponent.SheetChild.AddNote>(actual)
    }
}
