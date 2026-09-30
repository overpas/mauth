package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

internal class DefaultRootChildFactoryTest {

    private val rootGraphProviders = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootDependencies = FakeRootDependencies(),
        )
    private val noteListChild = RootComponent.Child.NoteList(FakeNoteListComponent())
    private val noteDetailChild = RootComponent.Child.NoteDetail(FakeNoteDetailComponent())
    private val builtConfigs = mutableListOf<Config>()

    private val sut = DefaultRootChildFactory(
        childBuilders = mapOf<KClass<*>, RootChildBuilder>(
            Config.NoteList::class to RootChildBuilder { _, _, _ -> noteListChild },
            Config.NoteDetail::class to RootChildBuilder { config, _, _ ->
                builtConfigs += config
                noteDetailChild
            },
        ),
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
    fun `NoteDetail config is passed to the builder`() {
        val expected = listOf<Config>(Config.NoteDetail(noteId = 7L))

        sut.create(
            config = Config.NoteDetail(noteId = 7L),
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootGraphProviders = rootGraphProviders,
        )

        assertEquals(expected, builtConfigs)
    }

    @Test
    fun `an unregistered config fails`() {
        val sut = DefaultRootChildFactory(
            childBuilders = emptyMap(),
        )

        val actual = runCatching {
            sut.create(
                config = Config.NoteList,
                componentContext = DefaultComponentContext(LifecycleRegistry()),
                rootGraphProviders = rootGraphProviders,
            )
        }.exceptionOrNull()

        assertIs<NoSuchElementException>(actual)
    }
}
