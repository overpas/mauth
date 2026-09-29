package by.overpas.notes.di

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.DefaultRootComponent.SheetConfig
import by.overpas.notes.RootChildFactory
import by.overpas.notes.RootNavigator
import by.overpas.notes.RootSheetChildFactory
import by.overpas.notes.RootStackNavigator
import by.overpas.notes.feature.add.note.di.AddNoteRootDependencies
import by.overpas.notes.feature.note.detail.di.NoteDetailRootDependencies
import by.overpas.notes.feature.note.list.di.NoteListRootDependencies
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface RootGraphProviders :
    NoteListRootDependencies,
    NoteDetailRootDependencies,
    AddNoteRootDependencies {

    @Provides
    @SingleIn(RootScope::class)
    fun rootNavigator(
        componentContext: ComponentContext,
        childFactory: RootChildFactory<Config>,
        sheetChildFactory: RootSheetChildFactory,
        stackNavigation: StackNavigation<Config>,
        slotNavigation: SlotNavigation<SheetConfig>,
    ): RootNavigator =
        RootStackNavigator(
            componentContext = componentContext,
            rootGraphProviders = this,
            childFactory = childFactory,
            sheetChildFactory = sheetChildFactory,
            stackNavigation = stackNavigation,
            slotNavigation = slotNavigation,
        )
}
