package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext

internal fun interface RootChildBuilder {

    fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}
