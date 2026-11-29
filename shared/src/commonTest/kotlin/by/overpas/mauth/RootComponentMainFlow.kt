package by.overpas.mauth

import by.overpas.mauth.main.MainFlowComponent

internal fun RootComponent.mainFlow(): MainFlowComponent =
    when (val current = child.value) {
        is RootComponent.Child.Main -> current.component
        is RootComponent.Child.Lock -> error("Root is locked")
    }
