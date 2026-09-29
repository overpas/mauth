package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.SheetConfig
import by.overpas.notes.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext

internal fun interface RootSheetChildFactory {

    fun create(
        config: SheetConfig,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.SheetChild
}
