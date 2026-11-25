package by.overpas.mauth.core.network

import kotlin.test.Test
import kotlin.test.assertFalse

internal class NetworkExceptionTest {

    @Test
    fun `the text form of an http failure does not hold its body`() {
        val sut = NetworkException.Http(status = 400, body = "hidden")

        val isHeld = "hidden" in sut.toString()

        assertFalse(isHeld)
    }
}
