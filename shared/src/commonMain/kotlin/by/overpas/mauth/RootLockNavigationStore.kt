package by.overpas.mauth

import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.main.di.MainFlowEntryPoint
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(RootScope::class)
internal class RootLockNavigationStore(
    componentContext: ComponentContext,
    lockChildBuilder: LockChildBuilder,
    mainFlowEntryPointFactory: MainFlowEntryPoint.Factory,
    slotNavigation: SlotNavigation<LockConfig>,
) {

    val lock: Value<ChildSlot<*, RootComponent.Child.Lock>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = null,
            initialConfiguration = { null },
            key = "lock",
            childFactory = { _, childContext ->
                lockChildBuilder.build(childContext)
            },
        )

    val main: RootComponent.Child.Main = RootComponent.Child.Main(
        mainFlowEntryPointFactory
            .create(componentContext.childContext(key = "main"))
            .mainFlowComponent,
    )

    internal data object LockConfig
}
