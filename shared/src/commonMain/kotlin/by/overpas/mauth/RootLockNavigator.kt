package by.overpas.mauth

import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value

internal interface RootLockNavigator {

    val lock: Value<ChildSlot<*, RootComponent.LockChild>>
}
