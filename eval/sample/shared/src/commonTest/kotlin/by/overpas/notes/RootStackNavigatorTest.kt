package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.DefaultRootComponent.SheetConfig
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

internal class RootStackNavigatorTest {

    private val graph = createGraphFactory<TestRootNavigationGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(LifecycleRegistry()),
            rootDependencies = FakeRootDependencies(),
        )
    private val rootDependencies = FakeRootDependencies()
    private val stackNavigation = StackNavigation<Config>()
    private val slotNavigation = SlotNavigation<SheetConfig>()
    private val sut = RootStackNavigator(
        componentContext = DefaultComponentContext(LifecycleRegistry()),
        rootGraphProviders = graph,
        childFactory = rootDependencies.rootChildFactory,
        sheetChildFactory = rootDependencies.rootSheetChildFactory,
        stackNavigation = stackNavigation,
        slotNavigation = slotNavigation,
    )

    @Test
    fun `the stack starts on NoteList`() {
        val actual = sut.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteList>(actual)
    }

    @Test
    fun `the stack starts with a single entry`() {
        val actual = sut.stack.value
            .items
            .size

        assertEquals(1, actual)
    }

    @Test
    fun `pushing NoteDetail makes it the active child`() {
        stackNavigation.pushNew(Config.NoteDetail(noteId = 1L))

        val actual = sut.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteDetail>(actual)
    }

    @Test
    fun `popping from NoteDetail returns to NoteList`() {
        stackNavigation.pushNew(Config.NoteDetail(noteId = 1L))

        stackNavigation.pop()
        val actual = sut.stack.value
            .active
            .instance

        assertIs<RootComponent.Child.NoteList>(actual)
    }

    @Test
    fun `activating AddNote shows the sheet`() {
        slotNavigation.activate(SheetConfig.AddNote)

        val actual = sut.sheet.value.child?.instance

        assertIs<RootComponent.SheetChild.AddNote>(actual)
    }

    @Test
    fun `dismissing AddNote hides the sheet`() {
        slotNavigation.activate(SheetConfig.AddNote)

        slotNavigation.dismiss()
        val actual = sut.sheet.value.child

        assertNull(actual)
    }
}
