package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.di.RootGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertIs

internal class RootStartedLockedTest {

    private val sut: RootComponent = createGraphFactory<RootGraph.Factory>()
        .create(
            componentContext = DefaultComponentContext(
                lifecycle = LifecycleRegistry(),
            ),
            rootDependencies = FakeRootDependencies(appLock = FakeAppLock(AppLockState.Locked)),
        )
        .rootComponent

    @Test
    fun `root built before its lifecycle is created while locked shows the lock child`() {
        val actual = sut.child.value

        assertIs<RootComponent.Child.Lock>(actual)
    }
}
