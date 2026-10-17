package by.overpas.mauth.core.platform

import kotlin.test.Test
import kotlin.test.assertTrue

class IosCameraAccessTest {

    private val sut = IosCameraAccess()

    @Test
    fun `camera access is supported`() {
        val isSupported = sut.isSupported

        assertTrue(isSupported)
    }
}
