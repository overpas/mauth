package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext

internal fun interface MainChildBuilder {

    fun build(componentContext: ComponentContext): RootComponent.Child.Main
}
