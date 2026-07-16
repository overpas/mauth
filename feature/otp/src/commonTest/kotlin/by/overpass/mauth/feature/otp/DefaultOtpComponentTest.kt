package by.overpass.mauth.feature.otp

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultOtpComponentTest {

    private val component = DefaultOtpComponent()

    @Test
    fun stateContainsCode() {
        val expected = OtpState("123456")

        val actual = component.state.value

        assertEquals(expected, actual)
    }
}
