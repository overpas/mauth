package by.overpas.mauth.codes

import kotlin.test.Test
import kotlin.test.assertEquals

class CodesComponentTest {

    private val component = DefaultCodesComponent()

    @Test
    fun `state contains code`() {
        val expected = CodesState("123456")

        val actual = component.state.value

        assertEquals(expected, actual)
    }
}
