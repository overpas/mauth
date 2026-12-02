package by.overpas.mauth.core.arch

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.destroy
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class LifecycleScopeTest {

    @Test
    fun `lifecycle scope is active until the lifecycle is destroyed`() {
        val lifecycle = LifecycleRegistry()
        val sut = DefaultComponentContext(lifecycle).lifecycleScope(StandardTestDispatcher())
        val expected = listOf(true, false)
        lifecycle.create()

        val isActiveBefore = sut.isActive
        lifecycle.destroy()
        val actual = listOf(isActiveBefore, sut.isActive)

        assertEquals(expected, actual)
    }
}
