package by.overpas.notes.di

import by.overpas.notes.RootComponent
import com.arkivanov.decompose.ComponentContext

interface RootEntryPoint {

    val rootComponent: RootComponent

    fun interface Factory {

        fun create(componentContext: ComponentContext): RootEntryPoint
    }
}
