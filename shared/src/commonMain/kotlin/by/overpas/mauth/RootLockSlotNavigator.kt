package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.LockConfig
import by.overpas.mauth.core.lock.AppLock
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
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class RootLockSlotNavigator(
    componentContext: ComponentContext,
    rootGraphProviders: RootGraphProviders,
    appLock: AppLock,
    lockChildBuilder: LockChildBuilder,
    slotNavigation: SlotNavigation<LockConfig>,
    mainDispatcher: CoroutineDispatcher,
) : RootLockNavigator {

    override val lock: Value<ChildSlot<*, RootComponent.LockChild>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = null,
            initialConfiguration = { LockConfig.forState(appLock.state.value) },
            key = "lock",
            childFactory = { _, childContext ->
                lockChildBuilder.build(childContext, rootGraphProviders)
            },
        )

    init {
        componentContext.lifecycle.doOnCreate {
            val scope = CoroutineScope(SupervisorJob() + mainDispatcher)
            componentContext.lifecycle.doOnDestroy { scope.cancel() }
            appLock.state
                .onEach { state ->
                    val config = LockConfig.forState(state)
                    if (config == null) {
                        slotNavigation.dismiss()
                    } else {
                        slotNavigation.activate(config)
                    }
                }
                .launchIn(scope)
        }
    }
}
