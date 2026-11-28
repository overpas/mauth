package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext

interface RootEntryPoint {

    val rootComponent: RootComponent

    fun interface Factory {

        fun create(componentContext: ComponentContext): RootEntryPoint
    }
}
