package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.LockConfig
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.lifecycleScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.RootScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal interface RootLockNavigator {

    val lock: Value<ChildSlot<*, RootComponent.Child.Lock>>
}

@Inject
@SingleIn(RootScope::class)
@ContributesBinding(RootScope::class)
internal class RootLockSlotNavigator(
    componentContext: ComponentContext,
    appLock: AppLock,
    lockChildBuilder: LockChildBuilder,
    slotNavigation: SlotNavigation<LockConfig>,
    @MainDispatcher mainDispatcher: CoroutineDispatcher,
) : RootLockNavigator {

    override val lock: Value<ChildSlot<*, RootComponent.Child.Lock>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = null,
            initialConfiguration = { LockConfig.forState(appLock.state.value) },
            key = "lock",
            childFactory = { _, childContext ->
                lockChildBuilder.build(childContext)
            },
        )

    init {
        componentContext.lifecycle.doOnCreate {
            appLock.state
                .onEach { state ->
                    val config = LockConfig.forState(state)
                    if (config == null) {
                        slotNavigation.dismiss()
                    } else {
                        slotNavigation.activate(config)
                    }
                }
                .launchIn(componentContext.lifecycleScope(mainDispatcher))
        }
    }
}
