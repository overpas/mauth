package by.overpas.mauth.core.lock

import kotlin.test.Test
import kotlin.test.assertEquals

internal class AppLockStateTest {

    @Test
    fun `only the unlocked state leaves the app visible`() {
        val sut = AppLockState.entries
        val expected = listOf(true, true, false)

        val actual = sut.map { it.isAppHidden }

        assertEquals(expected, actual)
    }
}
