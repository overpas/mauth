package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

internal class DefaultRootChildFactoryTest {

    private val rootGraphProviders = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootDependencies = FakeRootDependencies(),
        )
    private val noteListChild = RootComponent.Child.NoteList(FakeNoteListComponent())
    private val noteDetailChild = RootComponent.Child.NoteDetail(FakeNoteDetailComponent())
    private val builtNoteIds = mutableListOf<Long>()

    private val sut = DefaultRootChildFactory(
        noteListChildBuilder = RootChildBuilder { _, _, _ -> noteListChild },
        noteDetailChildBuilder = RootChildBuilder { config, _, _ ->
            builtNoteIds += config.noteId
            noteDetailChild
        },
    )

    @Test
    fun `NoteList config builds the note list child`() {
        val actual = sut.create(
            config = Config.NoteList,
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(noteListChild, actual)
    }

    @Test
    fun `NoteDetail config builds the note detail child`() {
        val actual = sut.create(
            config = Config.NoteDetail(noteId = 7L),
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertSame(noteDetailChild, actual)
    }

    @Test
    fun `NoteDetail config passes its note id to the builder`() {
        val expected = listOf(7L)

        sut.create(
            config = Config.NoteDetail(noteId = 7L),
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertEquals(expected, builtNoteIds)
    }
}
