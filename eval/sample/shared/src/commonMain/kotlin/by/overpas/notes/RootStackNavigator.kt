package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.DefaultRootComponent.SheetConfig
import by.overpas.notes.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value

internal interface RootNavigator {

    val stack: Value<ChildStack<*, RootComponent.Child>>

    val sheet: Value<ChildSlot<*, RootComponent.SheetChild>>
}

internal class RootStackNavigator(
    componentContext: ComponentContext,
    rootGraphProviders: RootGraphProviders,
    childFactory: RootChildFactory<Config>,
    sheetChildFactory: RootSheetChildFactory,
    stackNavigation: StackNavigation<Config>,
    slotNavigation: SlotNavigation<SheetConfig>,
) : RootNavigator {

    override val stack: Value<ChildStack<*, RootComponent.Child>> =
        componentContext.childStack(
            source = stackNavigation,
            serializer = Config.serializer(),
            initialStack = { listOf(Config.NoteList) },
            handleBackButton = true,
            childFactory = { config, childContext ->
                childFactory.create(
                    config = config,
                    componentContext = childContext,
                    rootGraphProviders = rootGraphProviders,
                )
            },
        )

    override val sheet: Value<ChildSlot<*, RootComponent.SheetChild>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = SheetConfig.serializer(),
            handleBackButton = true,
            childFactory = { config, childContext ->
                sheetChildFactory.create(
                    config = config,
                    componentContext = childContext,
                    rootGraphProviders = rootGraphProviders,
                )
            },
        )
}
