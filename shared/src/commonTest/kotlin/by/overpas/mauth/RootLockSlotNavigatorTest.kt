package by.overpas.mauth

import by.overpas.mauth.RootNavigationStore.LockConfig
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

internal class RootLockSlotNavigatorTest {

    private val slotNavigation = SlotNavigation<LockConfig>()
    private val navigationStore = RootNavigationStore(
        componentContext = DefaultComponentContext(
            lifecycle = LifecycleRegistry().apply { create() },
        ),
        lockChildBuilder = { RootComponent.Child.Lock(FakeLockScreenComponent()) },
        mainChildBuilder = { RootComponent.Child.Main(FakeMainFlowComponent()) },
        slotNavigation = slotNavigation,
    )
    private val sut: RootLockNavigator = RootLockSlotNavigator(slotNavigation)

    @Test
    fun `show lock fills the slot`() {
        sut.show()
        val actual = navigationStore.lock.value.child?.instance

        assertIs<RootComponent.Child.Lock>(actual)
    }

    @Test
    fun `hide lock empties the slot`() {
        sut.show()

        sut.hide()
        val actual = navigationStore.lock.value.child

        assertNull(actual)
    }
}
