package by.overpas.mauth.core.lock

import kotlin.test.Test
import kotlin.test.assertEquals

internal class AppLockStateTest {

    @Test
    fun `only the unlocked state leaves the app visible`() {
        val sut = AppLockState.entries
        val expected = mapOf(
            AppLockState.Checking to true,
            AppLockState.Locked to true,
            AppLockState.Unlocked to false,
        )

        val actual = sut.associateWith { it.isAccessBlocked }

        assertEquals(expected, actual)
    }
}
