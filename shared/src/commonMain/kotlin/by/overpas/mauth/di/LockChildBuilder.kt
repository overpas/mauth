package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext

internal fun interface LockChildBuilder {

    fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.LockChild
}
