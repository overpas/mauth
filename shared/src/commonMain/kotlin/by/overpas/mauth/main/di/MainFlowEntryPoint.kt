package by.overpas.mauth.main.di

import by.overpas.mauth.main.MainFlowComponent
import com.arkivanov.decompose.ComponentContext

internal interface MainFlowEntryPoint {

    val mainFlowComponent: MainFlowComponent

    fun interface Factory {

        fun create(componentContext: ComponentContext): MainFlowEntryPoint
    }
}
