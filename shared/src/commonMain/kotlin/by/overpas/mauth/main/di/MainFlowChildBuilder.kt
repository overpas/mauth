package by.overpas.mauth.main.di

import by.overpas.mauth.main.MainFlowComponent
import com.arkivanov.decompose.ComponentContext

internal fun interface MainFlowChildBuilder {

    fun build(
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child
}
