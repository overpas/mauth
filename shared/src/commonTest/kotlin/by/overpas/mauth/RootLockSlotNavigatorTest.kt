package by.overpas.mauth

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

internal class RootLockSlotNavigatorTest {

    private val sut: RootLockNavigator = RootLockSlotNavigator(
        componentContext = DefaultComponentContext(
            lifecycle = LifecycleRegistry().apply { create() },
        ),
        lockChildBuilder = { RootComponent.Child.Lock(FakeLockScreenComponent()) },
        slotNavigation = SlotNavigation(),
    )

    @Test
    fun `show lock fills the slot`() {
        sut.show()
        val actual = sut.lock.value.child?.instance

        assertIs<RootComponent.Child.Lock>(actual)
    }

    @Test
    fun `hide lock empties the slot`() {
        sut.show()

        sut.hide()
        val actual = sut.lock.value.child

        assertNull(actual)
    }
}
