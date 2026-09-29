package by.overpas.notes

import by.overpas.notes.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

class DefaultRootComponentTest {

    private val rootGraph = createGraphFactory<RootGraph.Factory>()
        .create(DefaultComponentContext(LifecycleRegistry()), FakeRootDependencies())

    private val sut = rootGraph.rootComponent

    @Test
    fun `initial child equals note list`() {
        val actual = sut.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteList>(actual)
    }

    @Test
    fun `sheet is empty initially`() {
        val actual = sut.sheet.value.child

        assertNull(actual)
    }
}
