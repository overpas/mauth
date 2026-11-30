package by.overpas.mauth

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.lifecycleScope
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.lock.RootLockStoreFactory
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.di.MainFlowEntryPoint
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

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
    navigationStore: RootLockNavigationStore,
    rootLockNavigator: RootLockNavigator,
    storeFactory: RootLockStoreFactory,
    @MainDispatcher mainDispatcher: CoroutineDispatcher,
) : RootComponent,
    ComponentContext by context {

    private val store = instanceKeeper.getStore {
        storeFactory.create(autoInit = true)
    }

    private val mainChild = RootComponent.Child.Main(
        mainFlowEntryPointFactory
            .create(childContext(key = "main"))
            .mainFlowComponent,
    )

    override val child: Value<RootComponent.Child> =
        navigationStore.lock.map { slot -> slot.child?.instance ?: mainChild }

    init {
        if (store.state.isAccessBlocked) rootLockNavigator.show() else rootLockNavigator.hide()
        lifecycle.doOnCreate {
            store.stateFlow
                .onEach { state ->
                    if (state.isAccessBlocked) {
                        rootLockNavigator.show()
                    } else {
                        rootLockNavigator.hide()
                    }
                }
                .launchIn(lifecycleScope(mainDispatcher))
        }
    }
}
