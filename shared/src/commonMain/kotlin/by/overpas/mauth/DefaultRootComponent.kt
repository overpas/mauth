package by.overpas.mauth

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.lifecycleScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.di.MainFlowEntryPoint
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.essenty.lifecycle.doOnCreate
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

interface RootComponent {

    val child: Value<Child>

    sealed interface Child {

        data class Main(val component: MainFlowComponent) : Child

        data class Lock(val component: LockScreenComponent) : Child
    }
}

@Inject
@SingleIn(RootScope::class)
@ContributesBinding(RootScope::class, binding<RootComponent>())
internal class DefaultRootComponent(
    context: ComponentContext,
    mainFlowEntryPointFactory: MainFlowEntryPoint.Factory,
    rootLockNavigator: RootLockNavigator,
    appLock: AppLock,
    @MainDispatcher mainDispatcher: CoroutineDispatcher,
) : RootComponent,
    ComponentContext by context {

    private val mainChild = RootComponent.Child.Main(
        mainFlowEntryPointFactory
            .create(childContext(key = "main"))
            .mainFlowComponent,
    )

    override val child: Value<RootComponent.Child> =
        rootLockNavigator.lock.map { slot -> slot.child?.instance ?: mainChild }

    init {
        when (appLock.state.value) {
            AppLockState.Unlocked -> rootLockNavigator.hide()
            AppLockState.Checking, AppLockState.Locked -> rootLockNavigator.show()
        }
        lifecycle.doOnCreate {
            lifecycleScope(mainDispatcher).launch(start = CoroutineStart.UNDISPATCHED) {
                appLock.state.collect { state ->
                    when (state) {
                        AppLockState.Unlocked -> rootLockNavigator.hide()
                        AppLockState.Checking, AppLockState.Locked -> rootLockNavigator.show()
                    }
                }
            }
        }
    }
}
