package by.overpas.mauth.main.di

import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext

internal fun interface MainFlowChildBuilder {

    fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child
}
