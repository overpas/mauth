package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.di.MainFlowEntryPoint
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding

interface RootComponent {

    val main: MainFlowComponent

    val lock: Value<ChildSlot<*, LockChild>>

    data class LockChild(val component: LockScreenComponent)
}

@Inject
@SingleIn(RootScope::class)
@ContributesBinding(RootScope::class, binding<RootComponent>())
internal class DefaultRootComponent(
    context: ComponentContext,
    mainFlowEntryPointFactory: MainFlowEntryPoint.Factory,
    rootLockNavigator: RootLockNavigator,
) : RootComponent,
    ComponentContext by context {

    override val main: MainFlowComponent = mainFlowEntryPointFactory
        .create(childContext(key = "main"))
        .mainFlowComponent

    override val lock: Value<ChildSlot<*, RootComponent.LockChild>> =
        rootLockNavigator.lock

    internal data object LockConfig {

        fun forState(state: AppLockState): LockConfig? =
            takeIf { state != AppLockState.Unlocked }
    }
}
