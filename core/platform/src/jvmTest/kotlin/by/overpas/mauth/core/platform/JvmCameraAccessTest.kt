package by.overpas.mauth.core.platform

import kotlin.test.Test
import kotlin.test.assertFalse

class JvmCameraAccessTest {

    private val sut = JvmCameraAccess()

    @Test
    fun `camera access is not supported`() {
        val isSupported = sut.isSupported

        assertFalse(isSupported)
    }
}
