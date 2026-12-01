package by.overpas.mauth

import by.overpas.mauth.RootNavigationStore.LockConfig
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

internal class RootNavigationStoreTest {

    private val slotNavigation = SlotNavigation<LockConfig>()
    private val sut = RootNavigationStore(
        componentContext = DefaultComponentContext(
            lifecycle = LifecycleRegistry().apply { create() },
        ),
        lockChildBuilder = { RootComponent.Child.Lock(FakeLockScreenComponent()) },
        mainChildBuilder = { RootComponent.Child.Main(FakeMainFlowComponent()) },
        slotNavigation = slotNavigation,
    )

    @Test
    fun `the slot starts empty`() {
        val actual = sut.lock.value.child

        assertNull(actual)
    }

    @Test
    fun `activating the slot builds the lock child`() {
        slotNavigation.activate(LockConfig)
        val actual = sut.lock.value.child?.instance

        assertIs<RootComponent.Child.Lock>(actual)
    }

    @Test
    fun `dismissing the slot removes the lock child`() {
        slotNavigation.activate(LockConfig)

        slotNavigation.dismiss()
        val actual = sut.lock.value.child

        assertNull(actual)
    }
}
