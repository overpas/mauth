package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.LockConfig
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class RootLockSlotNavigator(
    componentContext: ComponentContext,
    rootGraphProviders: RootGraphProviders,
    appLock: AppLock,
    lockChildBuilder: LockChildBuilder,
    slotNavigation: SlotNavigation<LockConfig>,
) : RootLockNavigator {

    override val lock: Value<ChildSlot<*, RootComponent.LockChild>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = null,
            initialConfiguration = {
                LockConfig.takeIf {
                    appLock.state.value !=
                        AppLockState.Unlocked
                }
            },
            key = "lock",
            childFactory = { _, childContext ->
                lockChildBuilder.build(childContext, rootGraphProviders)
            },
        )

    init {
        componentContext.lifecycle.doOnCreate {
            appLock.state
                .onEach { state ->
                    if (state == AppLockState.Unlocked) {
                        slotNavigation.dismiss()
                    } else {
                        slotNavigation.activate(LockConfig)
                    }
                }
                .launchIn(componentContext.instanceScope)
        }
    }
}
