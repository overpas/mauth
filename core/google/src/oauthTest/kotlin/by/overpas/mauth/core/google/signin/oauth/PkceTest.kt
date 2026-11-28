package by.overpas.mauth.core.google.signin.oauth

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class PkceTest {

    @Test
    fun `challenge of the verifier of RFC 7636 matches its example`() =
        runTest {
            val sut = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
            val expected = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"

            val actual = codeChallenge(sut)

            assertEquals(expected, actual)
        }
}
